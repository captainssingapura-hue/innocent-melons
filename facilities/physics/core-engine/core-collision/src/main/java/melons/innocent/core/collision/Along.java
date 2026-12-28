package melons.innocent.core.collision;

import java.util.Optional;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Standing;

/**
 * A body gone along its way until it touches a solid: each time as far as there is certainly room for, and closer to
 * the solid by ever smaller slices of the way, so nothing however thin is gone through however fast it goes. What it
 * goes past or away from it does not touch, however near; so one that is up against a wall may go along it or back.
 *
 * @param body the body
 * @param way  its way
 */
record Along(Body body, Way way) {

    /** How near is touching, in centimetres: a body is stopped so far off, and so begins its next tick in nothing. */
    private static final double TOUCHES = 0.5;
    /** How far any of it goes on at the least in a slice, in centimetres. */
    private static final double SLICE = 0.5;
    /** How fast it must come at a solid to touch it, in centimetres over the whole way: less is a rounding. */
    private static final double INTO = 1e-6;
    /** How much a solid's surface faces up or down for it to bear a body and not to bar it. */
    private static final double BEARS = 0.7;

    /** Where it first touches {@code solid}; nothing, where it goes all its way clear of it. */
    Optional<Contact> first(final Standing solid) {
        final Between between = new Between(solid);
        final double most = way.goes().length() + way.turns().length() * body.reaches();
        double gone = 0;
        while (gone < 1) {
            final Frame at = way.at(gone);
            final double left = most * (1 - gone) + TOUCHES;
            final Room room = between.room(body, at, left);
            if (room.far() > left) {
                return Optional.empty();
            }
            if (room.far() <= TOUCHES && Math.abs(room.out().up()) < BEARS && into(room, at) > INTO) {
                return Optional.of(new Contact(solid.path(), gone, between.touched(body, at, room), room.out()));
            }
            gone += Math.max(SLICE, room.far() - TOUCHES) / Math.max(SLICE, most);
        }
        return Optional.empty();
    }

    /** How fast the spot of the body that is nearest to the solid comes at it, in centimetres over the whole way. */
    private double into(final Room room, final Frame at) {
        final Spot goes = way.goes().plus(way.turns().cross(room.spot().minus(at.at())));
        return -goes.dot(room.out());
    }
}
