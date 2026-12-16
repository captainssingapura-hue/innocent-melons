package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.TreeSet;

/**
 * What any umbrella object must hold to, put to one of them: it knows nothing of what it is handed, and to pass it is
 * what it means to be an umbrella object. Its bounds hold all its parts, however deep; its own way to its parts misses
 * none; stood in a scene turned some way, with a few things put on it, a search finds what going one by one finds, and
 * the same with all of it turned and moved; the first look for what is solid leaves out none that is near by its own
 * shape, each shape holding to the laws of one; and a thing given one parent after another among its parts never jumps.
 *
 * <p>What it asks is by chance, and the same every time.
 *
 * @param umbrella what is asked
 * @param asks     how many times each thing is asked
 */
public record Laws(Umbrella umbrella, int asks) {

    /** How far two figures may differ that are the same, in centimetres. */
    private static final double SAME = 1e-5;
    private static final String IT = "it";
    private static final int PUT = 6;

    /** One thing or part where it truly is, and whether it is one that is asked by its own shape. */
    private record Stood(Path path, Place place, Optional<Form> form) {
    }

    /** Everything found wrong with it, in words; nothing, where it holds to all of them. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        held(new Path(IT), umbrella, problems);
        if (problems.isEmpty()) {
            final Random chance = new Random(asks);
            final double size = umbrella.bounds().size();
            searched(put(chance, size), chance, size, problems);
            handed(put(chance, size), chance, problems);
        }
        return List.copyOf(problems);
    }

    /** Its parts lie within its bounds, each is named by whoever asks where it is, and so on down. */
    private void held(final Path path, final Umbrella whole, final List<String> problems) {
        whole.form().flatMap(form -> new FormLaws(form, whole.bounds(), asks).problem()).ifPresent(
                wrong -> problems.add(path + ": " + wrong));
        final List<String> names = whole.parts(whole.bounds());
        if (names.size() != new TreeSet<>(names).size()) {
            problems.add(path + " names a part twice");
        }
        for (final String name : names) {
            final Umbrella.Fitted part = whole.part(name);
            final Bounds round = part.round();
            if (!within(whole.bounds(), round)) {
                problems.add(path.down(name) + " reaches out of what it is a part of");
            }
            if (!whole.parts(round).contains(name)) {
                problems.add(path.down(name) + " is not named where it is");
            }
            held(path.down(name), part.umbrella(), problems);
        }
    }

    private boolean within(final Bounds holds, final Bounds held) {
        final Bounds all = holds.and(held);
        return all.most().minus(holds.most()).length() < SAME && all.least().minus(holds.least()).length() < SAME;
    }

    private Spot spot(final Random chance, final double reach) {
        return new Spot((chance.nextDouble() - 0.5) * reach, (chance.nextDouble() - 0.5) * reach,
                (chance.nextDouble() - 0.5) * reach);
    }

    private Frame frame(final Random chance, final double reach) {
        return new Frame(spot(chance, reach), new Turn(spot(chance, 1).plus(new Spot(0, 1, 0)),
                chance.nextDouble() * 2 * Math.PI));
    }

    private Path any(final Scene scene, final Random chance) {
        Path path = new Path(IT);
        while (true) {
            final Umbrella here = scene.umbrella(path);
            final List<String> parts = here.parts(here.bounds());
            if (parts.isEmpty() || chance.nextInt(4) == 0) {
                return path;
            }
            path = path.down(parts.get(chance.nextInt(parts.size())));
        }
    }

    /** It stood in a scene of its own, turned some way, with a few small things put on it and on its parts. */
    private Scene put(final Random chance, final double size) {
        Scene scene = new Scene().changes().rooted(IT, umbrella, frame(chance, size)).scene();
        for (int put = 0; put < PUT; put++) {
            scene = scene.changes().set("put " + put, new Plain(new Bounds(new Spot(0, 0, 0), size / 20)),
                    any(scene, chance), frame(chance, size / 2)).scene();
        }
        return scene;
    }

    /** All of it, a part of what is solid as a whole being asked by no shape of its own. */
    private void all(final Path path, final Umbrella whole, final Frame frame, final boolean asked,
                     final List<Stood> all) {
        all.add(new Stood(path, new Place(whole.bounds(), frame), asked ? whole.form() : Optional.empty()));
        whole.parts(whole.bounds()).forEach(name -> {
            final Umbrella.Fitted part = whole.part(name);
            all(path.down(name), part.umbrella(), frame.with(part.stands()),
                    asked && whole.form().isEmpty(), all);
        });
    }

    /** A search finds what going through all one by one finds, here and with all of it turned and moved. */
    private void searched(final Scene scene, final Random chance, final double size, final List<String> problems) {
        final List<Stood> all = new ArrayList<>();
        scene.things().forEach((name, thing) -> all(new Path(name), thing.umbrella(), scene.frame(new Path(name)),
                true, all));
        final Frame whole = frame(chance, size * 10);
        final Changes moving = scene.changes();
        scene.roots().forEach(root -> moving.moved(root, whole.with(scene.frame(new Path(root)))));
        final Scene moved = moving.scene();
        final Apart apart = new Apart();
        for (int ask = 0; ask < asks; ask++) {
            final Place place = new Place(new Bounds(new Spot(0, 0, 0), chance.nextDouble() * size / 4),
                    frame(chance, size * 1.5).with(scene.frame(new Path(IT))));
            final double distance = ask % 2 == 0 ? 0 : chance.nextDouble() * size / 4;
            final List<Path> found = scene.near(place, distance);
            final TreeSet<Path> one = new TreeSet<>(all.stream()
                    .filter(stood -> apart.within(place, stood.place(), distance)).map(Stood::path).toList());
            if (!one.equals(new TreeSet<>(found)) || one.size() != found.size()) {
                problems.add("asked what is within " + distance + " of " + place + ", a search finds " + found.size()
                        + " and going one by one " + one.size());
            }
            final List<Path> solids = scene.solids(place, distance);
            final Spot spot = place.middle();
            all.stream().filter(stood -> !solids.contains(stood.path()) && stood.form().filter(form ->
                            form.off(stood.place().stands().inward(spot)).far() <= distance).isPresent())
                    .forEach(stood -> problems.add(stood.path() + " is within " + distance + " of " + spot
                            + " by its shape, and is not named"));
            if (!found.equals(moved.near(new Place(place.box(), whole.with(place.stands())), distance))) {
                problems.add("turned and moved, it is found otherwise within " + distance + " of " + place);
            }
        }
    }

    /** One of the things put is given one parent after another, and is where it was and held in all of them. */
    private void handed(final Scene put, final Random chance, final List<String> problems) {
        Scene scene = put;
        final Path path = new Path("put 0");
        final Place was = scene.place(path);
        for (int ask = 0; ask < asks; ask++) {
            final Path onto = any(scene, chance);
            scene = switch (ask % 4) {
                case 0 -> scene.changes().on(path.thing(), onto).scene();
                case 1 -> scene.changes().held(path.thing(), onto).scene();
                case 2 -> scene.changes().let(path.thing()).scene();
                default -> scene.changes().settled(path.thing()).scene();
            };
            final Place is = scene.place(path);
            for (int corner = 0; corner < 8; corner++) {
                if (is.corners().get(corner).minus(was.corners().get(corner)).length() > SAME) {
                    problems.add("given to " + onto + ", what was put on it jumps");
                    return;
                }
            }
            Optional<Path> above = scene.thing(path.thing()).attached().parent();
            while (above.isPresent()) {
                final Place holds = new Place(scene.full(above.get()), scene.frame(above.get()));
                if (is.corners().stream().anyMatch(corner -> holds.from(corner) > SAME)) {
                    problems.add(above.get() + " does not hold what is put on " + onto);
                    return;
                }
                above = above.get().up();
            }
        }
    }
}
