package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Pairing;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The world outside a walking engine: the surfaces there are to walk on, and which engine walks on each. It is this
 * that decides what a walker lands on: when an engine says the walker has left its surface, or when something comes
 * down from the air, the highest surface under the spot that is within a step above the feet and within a drop
 * below them, and that some engine is bound to walk on. An engine is found by the surface's kind of sub-world
 * paired with the kind of walking, through both trees; a surface no engine is bound for is not landed on.
 *
 * <p>Every surface is asked in turn, which serves a few; many are for the index to find.
 *
 * @param surfaces the surfaces there are
 * @param pairing  where a pair is looked for
 * @param bound    the walking engines, each by its pair
 * @param walking  the kind of walking that is done
 */
public record Grounds(List<Walkable> surfaces, Pairing pairing, Map<Pairing.Pair, Pacing> bound, Leaf<?> walking) {

    public Grounds {
        surfaces = List.copyOf(surfaces);
        bound = Map.copyOf(bound);
    }

    /**
     * A surface with its footing at a spot.
     *
     * @param on      the surface
     * @param footing what it tells a walk there
     */
    public record Landed(Walkable on, Footing footing) {
    }

    /** The engine that walks on {@code on}, if any is bound for its kind of sub-world with this walking. */
    public Optional<Pacing> pacing(final Walkable on) {
        return pairing.found(on.world(), walking, bound);
    }

    /**
     * What feet at {@code feet} land on: the highest surface under them no more than {@code up} over them and no
     * more than {@code down} under, that an engine is bound to walk on; nothing, where there is none.
     */
    public Optional<Landed> under(final Spot feet, final double up, final double down) {
        Optional<Landed> best = Optional.empty();
        for (final Walkable surface : surfaces) {
            final Optional<Footing> footing = surface.under(feet.across(), feet.along(), feet.up() + up, up + down);
            if (footing.isEmpty() || pacing(surface).isEmpty()) {
                continue;
            }
            final double high = footing.get().high();
            if (high <= feet.up() + up && high >= feet.up() - down
                    && (best.isEmpty() || high > best.get().footing().high())) {
                best = Optional.of(new Landed(surface, footing.get()));
            }
        }
        return best;
    }
}
