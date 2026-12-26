package melons.innocent.core.moves;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Standing;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.SubWorlds;

import java.util.Optional;

/**
 * A solid of the scene graph as a figure goes about it: what bars it and what it walks on, both by the solid's own
 * shape and neither said by anyone.
 *
 * @param solid the solid where it stands
 * @param grip  how well it grips, of one
 */
public record Solidly(Standing solid, double grip) implements Barring, Walkable {

    /** How high and how far down its highest is looked for, where no height is said: beyond its own bounds each way. */
    private static final double BEYOND = 1;

    @Override
    public boolean bars(final Bounds box, final Spot feet, final double steps, final double rises) {
        return solid.meets(box, spot -> spot.up() > feet.up() + steps
                + rises * Math.hypot(spot.across() - feet.across(), spot.along() - feet.along()));
    }

    @Override
    public String provider() {
        return solid.path().toString();
    }

    @Override
    public Leaf<?> world() {
        return new SubWorlds.GenericSubWorld();
    }

    @Override
    public Optional<Footing> at(final double across, final double along) {
        final Bounds round = solid.round();
        return under(across, along, round.most().up() + BEYOND, round.most().up() - round.least().up() + 2 * BEYOND);
    }

    @Override
    public Optional<Footing> under(final double across, final double along, final double from, final double reach) {
        return solid.top(across, along, from, reach).map(top -> new Footing(top.high(), grip, top.faces()));
    }
}
