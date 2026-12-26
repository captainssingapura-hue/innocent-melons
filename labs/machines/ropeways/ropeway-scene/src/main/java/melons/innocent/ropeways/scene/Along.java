package melons.innocent.ropeways.scene;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Freedom;
import melons.innocent.core.scene.Frame;

import java.util.Arrays;
import java.util.List;

/**
 * A closed course reckoned once, so that where a carrier hangs so far along it is found by halving and not by going
 * along the whole of it: how far along each of its spots is. What it gives is what the course itself gives, a frame
 * whose own nought is on the rope there and whose ahead is the way the rope heads over the ground.
 */
final class Along {

    private final Spot[] spots;
    private final double[] far;
    private final double whole;
    private final double sign;

    Along(final Freedom.Follows course) {
        final List<Spot> all = course.course();
        spots = all.toArray(new Spot[0]);
        far = new double[spots.length + 1];
        for (int at = 0; at < spots.length; at++) {
            far[at + 1] = far[at] + spots[(at + 1) % spots.length].minus(spots[at]).length();
        }
        whole = far[spots.length];
        // which way a frame turns for a heading: found once, by trying
        final Spot heads = course.at(0)[1];
        final double degrees = Math.toDegrees(Math.atan2(heads.across(), heads.along()));
        final Frame tried = new Frame(new Spot(0, 0, 0), degrees);
        sign = tried.outward(new Spot(0, 0, 1)).minus(heads).length() < 1e-6 ? 1 : -1;
    }

    /** How long the whole loop is. */
    double whole() {
        return whole;
    }

    /** Where a carrier's own frame lies when it is so {@code far} along, however many times round. */
    Frame frame(final double along) {
        final double within = ((along % whole) + whole) % whole;
        int found = Arrays.binarySearch(far, within);
        found = Math.min(spots.length - 1, found >= 0 ? found : -found - 2);
        // a piece of no length, where two spots are one, is passed over
        while (found < spots.length - 1 && far[found + 1] - far[found] < 1e-9) {
            found++;
        }
        final Spot from = spots[found];
        final Spot to = spots[(found + 1) % spots.length];
        final double piece = far[found + 1] - far[found];
        final double share = piece < 1e-9 ? 0 : (within - far[found]) / piece;
        final Spot goes = to.minus(from);
        final double level = Math.hypot(goes.across(), goes.along());
        final double degrees = level < 1e-9 ? 0 : Math.toDegrees(Math.atan2(goes.across(), goes.along()));
        return new Frame(from.plus(goes.times(share)), sign * degrees);
    }
}
