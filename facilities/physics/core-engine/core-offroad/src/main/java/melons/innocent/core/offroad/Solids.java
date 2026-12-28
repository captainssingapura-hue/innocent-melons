package melons.innocent.core.offroad;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Standing;
import melons.innocent.core.touch.Hold;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * The solids of a scene that are round a vehicle for a tick, gathered once and asked many times.
 *
 * @param scene the scene they are in
 * @param solids those that may be reached in the tick
 * @param holds how a tyre holds on what a surface is made of, or on one that does not say
 */
public record Solids(Scene scene, List<Standing> solids, Function<Optional<Node>, Hold> holds) implements Round {

    private static final double CM = 100;
    /** How far off a solid the nearest of it may be and be on it; how deep in another a spot is to be buried there. */
    private static final double ON = 0.5;
    private static final double BURIED = 2;
    /** How often the nearest of an edge is gone nearer to. */
    private static final int NEARER = 3;

    public Solids {
        solids = List.copyOf(solids);
    }

    /** Those of {@code scene} within {@code reach} metres of {@code middle}. */
    public Solids(final Scene scene, final Spot middle, final double reach,
                  final Function<Optional<Node>, Hold> holds) {
        this(scene, new Bounds(middle.times(CM), reach * CM), holds);
    }

    private Solids(final Scene scene, final Bounds box, final Function<Optional<Node>, Hold> holds) {
        this(scene, scene.solids(new Place(box), 0).stream().map(solid -> scene.standing(solid).within(box)).toList(),
                holds);
    }

    @Override
    public List<Near> near(final Spot spot, final double reach) {
        final Spot at = spot.times(CM);
        List<Near> found = List.of();
        for (final Standing solid : solids) {
            final Form.Off off = solid.off(at);
            if (off.far() < reach * CM) {
                final Spot on = nearest(solid, at, off);
                final Near near = near(at, on, off);
                if (near.far() < reach && !buried(solid, on)) {
                    found = found.isEmpty() ? new ArrayList<>(solids.size()) : found;
                    found.add(near);
                }
            }
        }
        return found;
    }

    /**
     * The nearest of a solid to {@code at}. A solid says how far off it is and never says too much, so beside an edge
     * it may say too little: then what it calls its nearest is not on it, and is gone nearer to.
     */
    private Spot nearest(final Standing solid, final Spot at, final Form.Off off) {
        Spot on = at.minus(off.out().times(off.far()));
        for (int step = 0; step < NEARER && off.far() > 0; step++) {
            final Form.Off again = solid.off(on);
            if (again.far() < ON) {
                break;
            }
            on = on.minus(again.out().times(again.far()));
        }
        return on;
    }

    private Near near(final Spot at, final Spot on, final Form.Off off) {
        final Spot way = at.minus(on);
        final double far = way.length();
        return off.far() <= ON || far <= ON ? new Near(off.far() / CM, off.out()) : new Near(far / CM, way.times(1
                / far));
    }

    /** Whether a spot of one solid is within another, as the side of a length of road is within the length after. */
    private boolean buried(final Standing of, final Spot on) {
        for (final Standing other : solids) {
            if (other != of && other.off(on).far() < -BURIED) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Pieces pieces() {
        return new Pieces(solids.stream().flatMap(solid -> solid.pieces().stream()).toList());
    }

    @Override
    public Hold tyre(final Spot spot) {
        final Spot at = spot.times(CM);
        return holds.apply(solids.stream().min(Comparator.comparingDouble(solid -> Math.abs(solid.off(at).far())))
                .flatMap(solid -> scene.madeOf(solid.path(), at)));
    }
}
