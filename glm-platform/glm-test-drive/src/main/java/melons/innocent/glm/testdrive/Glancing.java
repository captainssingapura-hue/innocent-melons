package melons.innocent.glm.testdrive;

import com.example.fxsuite.avatar.sim.Block;
import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.avatar.sim.Controls;
import com.example.fxsuite.avatar.sim.Lift;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.avatar.sim.Place;

import java.util.List;
import java.util.Optional;

/**
 * The car glancing off what it runs into at a slant, a barrier along a road, and gliding on along it, rather than
 * stopping dead: turned toward one side or the other, a little more each time, until its step takes it into nothing,
 * and going only so much as is along its new way. What it meets more nearly head on, it stops at, as ever.
 *
 * @param world what is in its way
 */
record Glancing(Obstacles world) {

    /** How far from the way a block runs the car may head and glance off it, and turn at most, in degrees. */
    private static final double MOST = 45;
    /** How much more it is turned each time it is tried. */
    private static final double STEP = 2;

    /** The car {@code was}, told {@code asked}, a step on: as it goes, or glancing off what it would run into. */
    Lift stepped(final Lift was, final Controls asked) {
        final Lift going = was.step(asked, Clock.STEP, world, List.of());
        return going.bumped() < 0 || was.ahead() == 0 ? going : glanced(was, asked, going.bumped()).orElse(going);
    }

    private Optional<Lift> glanced(final Lift was, final Controls asked, final int hit) {
        final Place at = was.place();
        Block nearest = null;
        for (int k = 0; k < world.blocks().size(); k++) {
            final Block block = world.blocks().get(k);
            if (world.pieces().get(k) == hit && (nearest == null || far(block, at) < far(nearest, at))) {
                nearest = block;
            }
        }
        if (nearest == null || Math.abs(Math.IEEEremainder(at.yaw() - nearest.yaw(), 180)) > MOST) {
            return Optional.empty();
        }
        for (double turned = STEP; turned <= MOST; turned += STEP) {
            for (final double way : new double[] {turned, -turned}) {
                final Lift glancing = was.carried(at, new Place(at.x(), at.z(), at.height(), at.yaw() + way))
                        .going(was.ahead() * Math.cos(Math.toRadians(way)), 0).step(asked, Clock.STEP, world,
                                List.of());
                if (glancing.bumped() < 0) {
                    return Optional.of(glancing);
                }
            }
        }
        return Optional.empty();
    }

    private double far(final Block block, final Place at) {
        return Math.hypot(block.x() - at.x(), block.z() - at.z());
    }
}
