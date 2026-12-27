package melons.innocent.ropeways.machine;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Freedom;

import java.util.ArrayList;
import java.util.List;

/**
 * A rope being laid in its loop: its two sides run half the lift's gauge to either side of the line's middle, as high
 * as the line's rope is there.
 *
 * @param gauge how far apart the rope's two sides run
 * @param ends  the line's ends
 * @param held  what holds the rope up
 */
record Looped(double gauge, Ends ends, Held held) {

    /** How far apart the course's spots are along a side, and how many a wheel's half turn is cut into. */
    private static final double APART = 250;
    private static final int ROUND = 12;

    /** The loop. */
    Loop loop() {
        return new Loop(course(), side());
    }

    private Freedom.Follows course() {
        final double length = ends.length();
        final double half = gauge / 2;
        final Spot goes = ends.goes();
        // to the right of the way the line goes, over the ground
        final Spot right = new Spot(goes.along(), 0, -goes.across());
        final List<Spot> course = new ArrayList<>();
        for (double far = 0; far < length; far += APART) {
            course.add(side(far, right, half));
        }
        course.add(side(length, right, half));
        wheel(course, length, goes, right, half, 1);
        for (double far = length; far > 0; far -= APART) {
            course.add(side(far, right, -half));
        }
        course.add(side(0, right, -half));
        wheel(course, 0, goes, right, half, -1);
        return new Freedom.Follows(course, true);
    }

    private Spot side(final double far, final Spot right, final double aside) {
        final Spot middle = ends.over(far);
        return new Spot(middle.across() + right.across() * aside, held.rope(far), middle.along() + right.along()
                * aside);
    }

    /** Half round a wheel: from the right side round beyond the line's end to the left, or back again. */
    private void wheel(final List<Spot> course, final double far, final Spot goes, final Spot right,
                       final double half, final double beyond) {
        final Spot middle = ends.over(far);
        final double high = held.rope(far);
        for (int at = 1; at < ROUND; at++) {
            final double turned = Math.PI * at / ROUND;
            final double aside = beyond * half * Math.cos(turned);
            final double out = beyond * half * Math.sin(turned);
            course.add(new Spot(middle.across() + right.across() * aside + goes.across() * out, high, middle.along()
                    + right.along() * aside + goes.along() * out));
        }
    }

    /** How long one side of the loop is, wheel to wheel, along the rope. */
    private double side() {
        double length = 0;
        Spot before = side(0, new Spot(0, 0, 0), 0);
        for (double far = APART; far < ends.length(); far += APART) {
            final Spot here = side(far, new Spot(0, 0, 0), 0);
            length += here.minus(before).length();
            before = here;
        }
        return length + side(ends.length(), new Spot(0, 0, 0), 0).minus(before).length();
    }
}
