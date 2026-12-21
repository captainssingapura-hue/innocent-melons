package melons.innocent.core.driving;

import java.util.ArrayList;
import java.util.List;

/**
 * A road as it states itself, from how it is told across at places one after another: the line a rider keeps to measured along, and
 * at even places along that how it lies, worked out once. Between two places what it says is had in between. Which
 * way it heads and how it bends are of that line as it goes, its bend a little smoothed, so a machine that keeps to
 * it does not feel the places it was told at.
 */
public final class Sampled implements Course {

    /** How far apart its places are, unless said, in metres; how many places either way a bend is smoothed over. */
    private static final double APART = 1;
    private static final int SMOOTHED = 2;
    /** How near two places told across are to be one. */
    private static final double SAME = 1e-6;

    private final double apart;
    private final double length;
    private final double[] x;
    private final double[] z;
    private final double[] up;
    private final double[] heading;
    private final double[] bend;
    private final double[] climb;
    private final double[] tilt;
    private final double[] left;
    private final double[] right;

    /** From {@code told}, in the order it goes, a place every metre. */
    public Sampled(final List<Across> told) {
        this(told, APART);
    }

    /** From {@code told}, in the order it goes, a place every {@code apart} metres. */
    public Sampled(final List<Across> told, final double apart) {
        final List<Across> once = once(told);
        if (once.size() < 2 || !(apart > 0)) {
            throw new IllegalArgumentException("a road goes from one place to another: " + once.size() + " places");
        }
        final double[] gone = gone(once);
        this.apart = apart;
        this.length = gone[gone.length - 1];
        final int count = (int) Math.ceil(length / apart) + 1;
        x = new double[count];
        z = new double[count];
        up = new double[count];
        left = new double[count];
        tilt = new double[count];
        right = new double[count];
        evened(once, gone);
        heading = headings();
        bend = smoothed(rates(heading));
        climb = rates(up);
    }

    /** {@code told} with no place twice running. */
    private List<Across> once(final List<Across> told) {
        final List<Across> once = new ArrayList<>();
        for (final Across one : told) {
            if (once.isEmpty() || Math.hypot(one.lineX() - once.getLast().lineX(), one.lineZ() - once.getLast().lineZ()) > SAME) {
                once.add(one);
            }
        }
        return once;
    }

    /** How far along its middle each place is. */
    private double[] gone(final List<Across> once) {
        final double[] gone = new double[once.size()];
        for (int k = 1; k < gone.length; k++) {
            gone[k] = gone[k - 1] + Math.hypot(once.get(k).lineX() - once.get(k - 1).lineX(), once.get(k).lineZ()
                    - once.get(k - 1).lineZ());
        }
        return gone;
    }

    /** Its places evenly along its middle, each had between the two places told round it. */
    private void evened(final List<Across> once, final double[] gone) {
        int k = 0;
        for (int i = 0; i < x.length; i++) {
            final double s = Math.min(i * apart, length);
            while (k < gone.length - 2 && gone[k + 1] < s) {
                k++;
            }
            final double t = Math.clamp((s - gone[k]) / (gone[k + 1] - gone[k]), 0, 1);
            final Across a = once.get(k);
            final Across b = once.get(k + 1);
            x[i] = a.lineX() + (b.lineX() - a.lineX()) * t;
            z[i] = a.lineZ() + (b.lineZ() - a.lineZ()) * t;
            up[i] = a.up() + (b.up() - a.up()) * t;
            left[i] = a.left() + (b.left() - a.left()) * t;
            tilt[i] = a.tilt() + (b.tilt() - a.tilt()) * t;
            right[i] = a.right() + (b.right() - a.right()) * t;
        }
    }

    /** Which way it heads at each place, from the places either side, never jumping a whole turn. */
    private double[] headings() {
        final double[] round = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            final int from = Math.max(0, i - 1);
            final int to = Math.min(x.length - 1, i + 1);
            final double turned = Math.atan2(x[to] - x[from], z[to] - z[from]);
            round[i] = i == 0 ? turned : round[i - 1] + Math.IEEEremainder(turned - round[i - 1], 2 * Math.PI);
        }
        return round;
    }

    /** How fast {@code of} changes along it, at each place. */
    private double[] rates(final double[] of) {
        final double[] rates = new double[of.length];
        for (int i = 0; i < of.length; i++) {
            final int from = Math.max(0, i - 1);
            final int to = Math.min(of.length - 1, i + 1);
            rates[i] = (of[to] - of[from]) / ((to - from) * apart);
        }
        return rates;
    }

    /** {@code of} evened over a few places either way. */
    private double[] smoothed(final double[] of) {
        final double[] even = new double[of.length];
        for (int i = 0; i < of.length; i++) {
            double sum = 0;
            double weight = 0;
            for (int k = -2 * SMOOTHED; k <= 2 * SMOOTHED; k++) {
                final int at = i + k;
                if (at >= 0 && at < of.length) {
                    final double w = Math.exp(-0.5 * k * k / (SMOOTHED * SMOOTHED));
                    sum += of[at] * w;
                    weight += w;
                }
            }
            even[i] = sum / weight;
        }
        return even;
    }

    @Override
    public double length() {
        return length;
    }

    @Override
    public Lie at(final double along) {
        final double s = Math.clamp(along, 0, length);
        final int i = Math.min((int) Math.floor(s / apart), x.length - 2);
        final double t = (s - i * apart) / (Math.min((i + 1) * apart, length) - i * apart);
        return new Lie(had(x, i, t), had(z, i, t), had(up, i, t), had(heading, i, t), had(bend, i, t), had(climb, i,
                t), had(tilt, i, t), had(left, i, t), had(right, i, t));
    }

    private double had(final double[] of, final int i, final double t) {
        return of[i] + (of[i + 1] - of[i]) * t;
    }
}
