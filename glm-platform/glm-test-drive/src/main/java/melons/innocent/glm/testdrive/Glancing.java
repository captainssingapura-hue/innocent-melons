package melons.innocent.glm.testdrive;

import com.example.fxsuite.avatar.sim.Block;
import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.avatar.sim.Controls;
import com.example.fxsuite.avatar.sim.Course;
import com.example.fxsuite.avatar.sim.Lift;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.avatar.sim.Place;
import com.example.fxsuite.avatar.sim.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * The car glancing off what it runs into at a slant, a barrier along a road, and gliding on along it, rather than
 * stopping dead: turned toward the way the barrier runs, and eased away from it, as little as lets its step take it
 * into nothing, going only so much as is along its new way; and never so that any corner of it is on the barrier or
 * past it.
 * What it meets more nearly head on, it stops at, as ever.
 *
 * @param world what is in its way
 */
record Glancing(Obstacles world) {

    /** How far from the way a block runs the car may head and glance off it, in degrees. */
    private static final double MOST = 45;
    /** How much more it is turned each time it is tried, in degrees. */
    private static final double TURN = 2;
    /** How far away from the barrier it may be eased, in centimetres, and by how much more each time. */
    private static final double[] EASED = {0, 5, 10, 20};

    /** The car {@code was}, told {@code asked}, a step on: as it goes, or glancing off what it would run into. */
    Lift stepped(final Lift was, final Controls asked) {
        final Lift going = was.step(asked, Clock.STEP, world, List.of());
        return going.bumped() < 0 || !(was.craft() instanceof Course.Chassis chassis) ? going
                : glanced(was, asked, going.bumped(), chassis).orElse(going);
    }

    /**
     * The car glancing off piece {@code hit}: turned toward the way it runs, no further, and else eased away from it
     * as well; its wheel, if turned toward it, let go meanwhile, so that it is not turned back into it.
     */
    private Optional<Lift> glanced(final Lift was, final Controls asked, final int hit, final Course.Chassis chassis) {
        final Place at = was.place();
        final Optional<Block> rail = nearest(at, hit);
        if (rail.isEmpty()) {
            return Optional.empty();
        }
        final double slant = Math.IEEEremainder(at.yaw() - rail.get().yaw(), 180);
        final double side = Math.signum(rail.get().toLocal(new Vec3(at.x(), 0, at.z())).x());
        if (Math.abs(slant) > MOST || side == 0) {
            return Optional.empty();
        }
        // away from the barrier, square across the way it runs; and whether turning right heads the car toward it
        final double awayX = side * Math.cos(Math.toRadians(rail.get().yaw()));
        final double awayZ = -side * Math.sin(Math.toRadians(rail.get().yaw()));
        final double rightward = Math.cos(Math.toRadians(at.yaw())) * awayX
                - Math.sin(Math.toRadians(at.yaw())) * awayZ;
        final Controls calm = asked.sideways() * rightward < 0 ? new Controls(asked.forward(), 0, asked.turn(),
                asked.lift(), asked.run(), asked.trigger(), asked.aim(), asked.actions(), asked.bomb(), asked.strafe())
                : asked;
        for (final double eased : EASED) {
            for (double turned = 0; turned <= Math.abs(slant); turned = Math.min(Math.abs(slant), turned + TURN)) {
                final Lift glancing = was.carried(at, new Place(at.x() + awayX * eased, at.z() + awayZ * eased,
                        at.height(), at.yaw() - Math.signum(slant) * turned)).going(was.ahead() * Math.cos(Math
                                .toRadians(turned)), 0).step(calm, Clock.STEP, world, List.of());
                if (glancing.bumped() < 0 && clear(glancing.place(), chassis, rail.get(), side)) {
                    return Optional.of(glancing);
                }
                if (turned == Math.abs(slant)) {
                    break;
                }
            }
        }
        return Optional.empty();
    }

    /** The block of piece {@code hit} nearest {@code at}. */
    private Optional<Block> nearest(final Place at, final int hit) {
        Block nearest = null;
        for (int k = 0; k < world.blocks().size(); k++) {
            final Block block = world.blocks().get(k);
            if (world.pieces().get(k) == hit && (nearest == null || far(block, at) < far(nearest, at))) {
                nearest = block;
            }
        }
        return Optional.ofNullable(nearest);
    }

    /** Whether every corner of the car at {@code at} is on {@code side} of {@code rail}, clear of it. */
    private boolean clear(final Place at, final Course.Chassis chassis, final Block rail, final double side) {
        final double yaw = Math.toRadians(at.yaw());
        for (final double along : new double[] {-chassis.length() / 2, chassis.length() / 2}) {
            for (final double across : new double[] {-chassis.width() / 2, chassis.width() / 2}) {
                final double x = at.x() + along * Math.sin(yaw) + across * Math.cos(yaw);
                final double z = at.z() + along * Math.cos(yaw) - across * Math.sin(yaw);
                if (rail.toLocal(new Vec3(x, 0, z)).x() * side <= rail.halfWidth()) {
                    return false;
                }
            }
        }
        return true;
    }

    private double far(final Block block, final Place at) {
        return Math.hypot(block.x() - at.x(), block.z() - at.z());
    }
}
