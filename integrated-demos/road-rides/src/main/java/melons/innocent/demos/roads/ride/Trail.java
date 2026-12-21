package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/** Where the motorcycle has been of late, told so far back along that: in centimetres. */
final class Trail {

    /** How far back it is kept, and how far apart its places are. */
    private static final double KEPT = 4_500;
    private static final double APART = 20;

    private final Deque<Vec3> places = new ArrayDeque<>();

    /** Come to {@code at}, straight on as it {@code heads}, in degrees as a compass goes. */
    Trail(final Vec3 at, final double heads) {
        final double heading = Math.toRadians(heads);
        for (double back = KEPT; back >= 0; back -= APART) {
            places.addFirst(at.minus(new Vec3(Math.sin(heading), 0, Math.cos(heading)).times(back)));
        }
    }

    /** Gone on to {@code at}; a place it is set down at far off begins it anew, heading as it {@code heads}. */
    Trail gone(final Vec3 at, final double heads) {
        final double off = at.minus(places.getFirst()).length();
        if (off > 10 * APART) {
            return new Trail(at, heads);
        }
        if (off >= APART) {
            places.addFirst(at);
            if (places.size() > KEPT / APART + 1) {
                places.removeLast();
            }
        }
        return this;
    }

    /** Where it was so far back along the way it came to {@code at}. */
    Vec3 back(final Vec3 at, final double far) {
        final Iterator<Vec3> before = places.iterator();
        Vec3 last = at;
        double left = far;
        while (before.hasNext()) {
            final Vec3 next = before.next();
            final double length = next.minus(last).length();
            if (length >= left && length > 0) {
                return last.plus(next.minus(last).times(left / length));
            }
            left -= length;
            last = next;
        }
        return last;
    }
}
