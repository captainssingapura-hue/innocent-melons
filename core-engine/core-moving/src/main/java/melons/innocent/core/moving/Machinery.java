package melons.innocent.core.moving;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * The one place where things that move are taken a tick on, whatever they are. Each thing's own motion gives its next
 * pose; here that is put in the scene, and with it everything that is attached to what moved is elsewhere, with nothing
 * said of it. A part that would come into somebody or something, or take whoever rides it into something, does not
 * move, and its motion is told.
 *
 * @param motions which motion moves which thing, by the thing's name
 */
public record Machinery(SortedMap<String, Mover> motions) {

    /** How much over somebody's feet counts: what comes up under those they are set on, and it is not in their way. */
    private static final double UNDERFOOT = 10;
    /** How far about what moves other things are looked for, and how much nearer one must come to be come at. */
    private static final double ASIDE = 0.1;
    private static final double COMES = 1e-6;

    public Machinery {
        motions = Collections.unmodifiableSortedMap(new TreeMap<>(motions));
    }

    /** Moving things by {@code motions}. */
    public Machinery(final Map<String, Mover> motions) {
        this(new TreeMap<>(motions));
    }

    /** {@code scene} a tick of so many {@code seconds} on. Where nothing moves it is the very same scene. */
    public Scene ticked(final Scene scene, final double seconds) {
        Scene now = scene;
        for (final Map.Entry<String, Mover> each : motions.entrySet()) {
            if (now.things().containsKey(each.getKey())) {
                now = ticked(now, new Path(each.getKey()), each.getValue(), seconds);
            }
        }
        return now;
    }

    private Scene ticked(final Scene now, final Path thing, final Mover motion, final double seconds) {
        final Optional<Posing> before = now.state(thing).map(Posing.class::cast);
        final Pose was = before.map(Posing::pose).orElse(new Pose(Map.of()));
        if (motion.idle(before)) {
            return now;
        }
        final Map<String, Double> loads = loads(now, thing);
        final TreeSet<String> barred = new TreeSet<>();
        // told of each part that is in something's way it gives another pose, till none is: at most once for each part
        while (true) {
            final Posing next = motion.ticked(before, new Felt(barred, loads), seconds);
            if (before.equals(Optional.of(next))) {
                return now;
            }
            final Scene then = now.changes().state(thing, Optional.of(next)).scene();
            final List<String> more = next.pose().far().keySet().stream()
                    .filter(part -> !barred.contains(part) && next.pose().of(part) != was.of(part))
                    .filter(part -> bars(now, then, new Path(thing.thing(), part.split(Pose.IN)))).toList();
            if (more.isEmpty()) {
                return then;
            }
            barred.addAll(more);
        }
    }

    /** The weight of everybody on each part of {@code thing}, whatever they stand on that is on it. */
    private Map<String, Double> loads(final Scene scene, final Path thing) {
        final Map<String, Double> loads = new HashMap<>();
        scene.things().forEach((name, is) -> {
            if (is.umbrella() instanceof Body body) {
                bearer(scene, name, thing).ifPresent(path -> IntStream.rangeClosed(1, path.parts().size()).forEach(
                        deep -> loads.merge(String.join(Pose.IN, path.parts().subList(0, deep)), body.heavy(),
                                Double::sum)));
            }
        });
        return loads;
    }

    /** The part of {@code thing} that bears the one called {@code name}, itself or by whatever is on it. */
    private Optional<Path> bearer(final Scene scene, final String name, final Path thing) {
        Optional<Path> on = scene.thing(name).attached().parent();
        while (on.isPresent() && !on.get().thing().equals(thing.thing())) {
            on = scene.thing(on.get().thing()).attached().parent();
        }
        return on;
    }

    /** Whether the part at {@code path} comes into anybody or anything, or takes a rider into something. */
    private boolean bars(final Scene now, final Scene then, final Path path) {
        final Path thing = new Path(path.thing());
        final Place whole = new Place(then.full(path), then.frame(path));
        final Set<Path> moved = then.solids(whole, 0).stream().filter(solid -> goes(then, solid, path))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        // what else there is near any of it: most often nothing, and then nothing of it is looked at one by one
        final List<Path> others = then.solids(whole, ASIDE).stream()
                .filter(other -> !other.thing().equals(thing.thing()) && !moved.contains(other)).toList();
        return then.things().entrySet().stream().filter(one -> one.getValue().umbrella() instanceof Body).anyMatch(
                one -> {
                    final Body body = (Body) one.getValue().umbrella();
                    final List<Bounds> is = over(body.filled(then.frame(new Path(one.getKey()))));
                    return bearer(then, one.getKey(), thing).filter(on -> within(on, path)).isPresent()
                            ? taken(now, then, over(body.filled(now.frame(new Path(one.getKey())))), is, moved)
                            : is.stream().anyMatch(box -> then.solids(new Place(box), 0).stream()
                                    .filter(moved::contains).anyMatch(
                                            solid -> then.standing(solid).meets(box)
                                            && nearer(now, then, solid, box.middle())));
                }) || others.stream().anyMatch(other -> struck(now, then, other, moved));
    }

    /** Whether one who rides is taken into a solid that does not go along, which they were not in before. */
    private boolean taken(final Scene now, final Scene then, final List<Bounds> was, final List<Bounds> is,
                          final Set<Path> moved) {
        return is.stream().flatMap(box -> then.solids(new Place(box), 0).stream()).distinct()
                .filter(solid -> !moved.contains(solid))
                .anyMatch(solid -> is.stream().anyMatch(then.standing(solid)::meets)
                        && was.stream().noneMatch(now.standing(solid)::meets));
    }

    /**
     * Whether a {@code solid} that moved has come against any other thing that did not go along and that it did not
     * touch before, as a table touches the deck it stands on. */
    private boolean struck(final Scene now, final Scene then, final Path other, final Set<Path> moved) {
        return then.solids(then.place(other), ASIDE).stream().filter(moved::contains)
                .anyMatch(solid -> then.standing(solid).touches(then.standing(other))
                        && !now.standing(solid).touches(now.standing(other))
                        && nearer(now, then, solid, then.place(other).middle()));
    }

    /** Whether the solid goes with the part at {@code path}: it is of it, or of something that is on it. */
    private boolean goes(final Scene scene, final Path solid, final Path path) {
        return solid.thing().equals(path.thing()) ? within(solid, path)
                : bearer(scene, solid.thing(), new Path(path.thing())).filter(on -> within(on, path)).isPresent();
    }

    /** Whether {@code path} is {@code whole} or a part of it. */
    private boolean within(final Path path, final Path whole) {
        return path.parts().size() >= whole.parts().size()
                && path.parts().subList(0, whole.parts().size()).equals(whole.parts());
    }

    private boolean nearer(final Scene now, final Scene then, final Path solid, final Spot middle) {
        return then.off(solid, middle).far() < now.off(solid, middle).far() - COMES;
    }

    /** {@code boxes} without what is just over the ground. */
    private List<Bounds> over(final List<Bounds> boxes) {
        return boxes.stream().map(box -> new Bounds(box.least().plus(new Spot(0, Math.min(UNDERFOOT,
                (box.most().up() - box.least().up()) / 2), 0)), box.most())).toList();
    }
}
