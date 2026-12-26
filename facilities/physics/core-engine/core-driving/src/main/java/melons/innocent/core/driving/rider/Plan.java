package melons.innocent.core.driving.rider;

import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Pulling;
import melons.innocent.core.driving.balance.Bike;

/**
 * How fast a motorcycle may go at each place along a road, worked out from what the road states of itself, in three
 * passes: at each place, as fast as its bend allows at the most it may lean, and no faster than its lean can change
 * where the bend changes; then back along it, lower wherever it could not be braked for in time; then on along it,
 * lower wherever it could not be reached by pulling from the place before. Braking and pulling share the grip the bend
 * leaves; the road's climb helps the one and hinders the other. It stops at either end. In metres and seconds.
 */
public final class Plan {

    /** How far apart its places are. */
    private static final double APART = 2;
    /** How many places either side a change of bend is looked at over; how many times a speed is settled. */
    private static final int OVER = 3;
    private static final int SETTLED = 4;
    private static final double SLOWEST = 1;

    private final double[] speeds;
    private final double length;

    /**
     * For {@code bike} on {@code course}, where the world pulls {@code pull}, gathering speed as {@code pulls} could,
     * riding {@code pace} of the most and no faster than {@code fastest}.
     */
    public Plan(final Bike bike, final Course course, final double pull, final Pulling pulls, final double pace,
                final double fastest) {
        this.length = course.length();
        final int count = (int) Math.ceil(length / APART) + 1;
        final double[] bend = new double[count];
        final double[] climb = new double[count];
        for (int i = 0; i < count; i++) {
            bend[i] = course.at(i * APART).bend();
            climb[i] = Math.sin(Math.atan(course.at(i * APART).climb())) * pull;
        }
        this.speeds = new Passes(bike, pull, pulls, pace, bend, climb).planned(fastest);
    }

    /** How fast it may go so far along the road. */
    public double speed(final double along) {
        final double s = Math.clamp(along, 0, length) / APART;
        final int i = Math.min((int) Math.floor(s), speeds.length - 2);
        final double t = Math.min(1, s - i);
        return speeds[i] + (speeds[i + 1] - speeds[i]) * t;
    }

    /** The three passes over a road told at even places. */
    private record Passes(Bike bike, double pull, Pulling pulls, double pace, double[] bend, double[] climb) {

        double[] planned(final double fastest) {
            final int n = bend.length;
            final double[] v = new double[n];
            final double sideways = pull * Math.tan(Math.min(bike.leans(), Math.atan(bike.grip()))) * pace;
            for (int i = 0; i < n; i++) {
                v[i] = Math.min(fastest, Math.sqrt(sideways / Math.max(Math.abs(bend[i]), 1e-6)));
                v[i] = leaning(i, v[i]);
            }
            v[0] = 0;
            v[n - 1] = 0;
            for (int pass = 0; pass < 2; pass++) {
                for (int i = n - 2; i >= 0; i--) {
                    final double braking = Math.max(SLOWEST, bike.stops() * pace * left(i + 1, v[i + 1])
                            + climb[i + 1]);
                    v[i] = Math.min(v[i], Math.sqrt(v[i + 1] * v[i + 1] + 2 * braking * APART));
                }
                for (int i = 0; i < n - 1; i++) {
                    final double gathering = Math.min(pulls.most(v[i]) - pulls.lost(v[i]), bike.grip() * pull * pace
                            * left(i, v[i])) - climb[i];
                    v[i + 1] = Math.min(v[i + 1], Math.sqrt(Math.max(SLOWEST, v[i] * v[i] + 2 * gathering * APART)));
                }
            }
            return v;
        }

        /** No faster at place {@code i} than its lean can change as fast as the bend there changes. */
        private double leaning(final int i, final double fast) {
            final double changes = Math.abs(bend[Math.min(bend.length - 1, i + OVER)] - bend[Math.max(0, i - OVER)])
                    / (2 * OVER * APART);
            if (changes < 1e-7) {
                return fast;
            }
            double v = fast;
            for (int k = 0; k < SETTLED; k++) {
                final double most = Math.min(bike.fastest(), 0.3 * bike.quickness(v, 0) * bike.most(v, pull)) * pace;
                v = Math.min(v, Math.cbrt(most * pull / changes));
            }
            return v;
        }

        /** How much of the grip the bend leaves over at place {@code i} going {@code v}, as a share. */
        private double left(final int i, final double v) {
            final double used = v * v * Math.abs(bend[i]) / (bike.grip() * pull * pace);
            return Math.sqrt(Math.max(0, 1 - Math.min(1, used * used)));
        }
    }
}
