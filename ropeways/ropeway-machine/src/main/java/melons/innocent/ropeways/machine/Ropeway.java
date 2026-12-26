package melons.innocent.ropeways.machine;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Freedom;

import java.util.function.DoubleBinaryOperator;

/**
 * A ropeway on a land: a lift's sizes, its line from one station to the other with its towers, the rope's loop, and
 * where each carrier is at any moment. Everything of it follows from the lift, the two places and the land.
 *
 * @param lift  the lift
 * @param lower its lower wheel's middle on the ground
 * @param upper its upper wheel's
 * @param land  how high the land is so far across and along, in centimetres
 */
public record Ropeway(Lift lift, Spot lower, Spot upper, DoubleBinaryOperator land) {

    /** Its line. */
    public Line line() {
        return new Line(lift, lower, upper, land);
    }

    /** The course its carriers follow. */
    public Freedom.Follows course() {
        return new Loop(line()).course();
    }

    /** Where its carriers are when. */
    public Timetable timetable() {
        final Loop loop = new Loop(line());
        return new Timetable(lift, loop.course().length(), loop.wheels());
    }
}
