package melons.innocent.core.free;

import java.util.stream.Stream;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.collision.Colliding;
import melons.innocent.core.collision.Touch;
import melons.innocent.core.collision.Way;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Standing;
import melons.innocent.core.touch.Hold;

/**
 * The solids of a scene that are round a vehicle for a tick, gathered once and asked many times. What its bodywork
 * comes to of all that stands on the land, the core's collision engine finds; the land itself its feelers feel.
 *
 * @param scene  the scene they are in
 * @param land   of those that may be reached in the tick, the land
 * @param others the rest of them: roads, and what stands beside them
 * @param holds  how a tyre holds on what a surface is made of, or on one that does not say
 */
public record Solids(Scene scene, List<Standing> land, List<Standing> others,
                     Function<Optional<Node>, Hold> holds) implements Round {

    private static final double CM = 100;
    /** How deep in another solid a spot is to be buried there; how near the land is on it. */
    private static final double BURIED = 2;
    private static final double ON = 1;
    /** How far off a solid bodywork is kept, so that it never begins a tick within one. */
    private static final double OFF = 0.5;

    public Solids {
        land = List.copyOf(land);
        others = List.copyOf(others);
    }

    /**
     * Those of {@code scene} within {@code reach} metres of {@code middle}, the things that {@code is} land by name.
     */
    public Solids(final Scene scene, final Spot middle, final double reach, final Predicate<String> is,
                  final Function<Optional<Node>, Hold> holds) {
        this(scene, scene.solids(new Place(new Bounds(middle.times(CM), reach * CM)), 0).stream().map(scene::standing)
                .toList(), new Bounds(middle.times(CM), reach * CM), is, holds);
    }

    /** {@code found} of {@code scene}, each as far as {@code box} goes. */
    public Solids(final Scene scene, final List<Standing> found, final Bounds box, final Predicate<String> is,
                  final Function<Optional<Node>, Hold> holds) {
        this(scene, found.stream().filter(solid -> is.test(solid.path().thing())).map(solid -> solid.within(box))
                .toList(), found.stream().filter(solid -> !is.test(solid.path().thing())).map(solid -> solid.within(
                        box)).toList(), holds);
    }

    @Override
    public Solids about(final Spot spot, final double reach) {
        final Bounds box = new Bounds(spot.times(CM), reach * CM);
        return new Solids(scene, about(land, box), about(others, box), holds);
    }

    private List<Standing> about(final List<Standing> solids, final Bounds box) {
        return solids.stream().filter(solid -> solid.round().overlaps(box)).map(solid -> solid.within(box)).toList();
    }

    @Override
    public List<Near> near(final Spot spot, final double reach) {
        final Spot at = spot.times(CM);
        final List<Near> found = new ArrayList<>();
        found(at, reach * CM, any -> true).filter(one -> !buried(one.of(), one.on())).forEach(one -> found.add(one
                .near()));
        return found;
    }

    /** Whether each is buried is asked from the nearest on, till one is not: there may be hundreds in a village. */
    @Override
    public Optional<Near> nearest(final Spot spot, final double reach, final Predicate<Near> is) {
        return found(spot.times(CM), reach * CM, is).sorted(Comparator.comparingDouble(one -> one.near().far()))
                .filter(one -> !buried(one.of(), one.on())).findFirst().map(Found::near);
    }

    /** A solid near a spot, the spot of it that is nearest, and what that comes to. */
    private record Found(Standing of, Spot on, Near near) {
    }

    /** Those less than {@code reach} from {@code at}, buried there in others or not. */
    private Stream<Found> found(final Spot at, final double reach, final Predicate<Near> is) {
        final Bounds box = new Bounds(at, reach);
        return Stream.concat(land.stream(), others.stream()).filter(solid -> solid.round().overlaps(box) &&
                solid.off(at) .far() < reach).flatMap(solid -> {
                    final Form.Off off = solid.nearest(at);
                    final Near near = new Near(off.far() / CM, off.out());
                    return off.far() < reach && is.test(near) ? Stream.of(new Found(solid, at.minus(off.out().times(off
                            .far())), near)) : Stream.empty();
                });
    }

    /** Whether a spot of one solid is within another, as the side of a length of road is within the length after. */
    private boolean buried(final Standing of, final Spot on) {
        return Stream.concat(land.stream(), others.stream()).anyMatch(other -> other != of && other.round().holds(on)
                && other.off(on).far() < -BURIED);
    }

    @Override
    public List<Met> met(final Bulk bulk, final Moves from, final Moves to) {
        final List<Met> met = new ArrayList<>();
        for (final Touch touch : new Colliding().touches(others, bulk.fills(), new Way(frame(from), frame(to)))) {
            met.add(new Met(touch.what(), touch.own().times(1 / CM), touch.out(), (touch.plane() + OFF)
                    / CM));
        }
        for (final Spot own : bulk.feelers()) {
            felt(own, to.at().plus(to.turned().turned(own)).times(CM)).ifPresent(met::add);
        }
        return met;
    }

    /** What the land does to a spot of the bodywork that would come {@code at} there: nothing, over it. */
    private Optional<Met> felt(final Spot own, final Spot at) {
        Optional<Met> felt = Optional.empty();
        double least = ON;
        for (final Standing one : land) {
            final Form.Off off = one.off(at);
            if (off.far() < least) {
                least = off.far();
                felt = Optional.of(new Met(one.path(), own, off.out(), (at.dot(off.out()) - off.far()) / CM));
            }
        }
        return felt;
    }

    private Frame frame(final Moves moves) {
        return new Frame(moves.at().times(CM), moves.turned());
    }

    @Override
    public Hold tyre(final Spot spot) {
        final Spot at = spot.times(CM);
        Optional<Standing> on = Optional.empty();
        double least = Double.POSITIVE_INFINITY;
        for (final List<Standing> some : List.of(land, others)) {
            for (final Standing solid : some) {
                final double far = Math.abs(solid.off(at).far());
                if (far < least) {
                    least = far;
                    on = Optional.of(solid);
                }
            }
        }
        return holds.apply(on.flatMap(solid -> scene.madeOf(solid.path(), at)));
    }
}
