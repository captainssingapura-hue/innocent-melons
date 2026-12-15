package melons.innocent.singapore.making;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.tracing.Trace;
import melons.innocent.road.tracing.Traced;

import java.util.ArrayList;
import java.util.List;

/**
 * A chain whose line is laid: what it was traced into, and how far along it each of its stretches ends, so that how
 * many lanes it has is known anywhere along it. Where lanes leave it or join it, that is moved to where they do.
 */
final class Line {

    private static final double LOOK = 400;

    private final Chain chain;
    private final Traced traced;
    private final Alignment alignment;
    private final Trace real;
    private final double[] ends;
    private final boolean[] claimed;
    private final List<Double> pins = new ArrayList<>();

    Line(final Chain chain, final Traced traced, final Alignment alignment, final Trace real) {
        this.chain = chain;
        this.traced = traced;
        this.alignment = alignment;
        this.real = real;
        final List<Way> ways = chain.ways();
        this.ends = new double[ways.size()];
        this.claimed = new boolean[ways.size()];
        final double length = alignment.road().length();
        final double scale = length / chain.length();
        double at = 0;
        for (int k = 0; k < ends.length; k++) {
            at += ways.get(k).length();
            ends[k] = k == ends.length - 1 ? length : Math.max(k == 0 ? 0 : ends[k - 1],
                    beside(ways.get(k).places().getLast(), at * scale));
        }
    }

    Chain chain() {
        return chain;
    }

    Traced traced() {
        return traced;
    }

    Alignment alignment() {
        return alignment;
    }

    /** The real road's line where it runs apart from any other. */
    Trace real() {
        return real;
    }

    double length() {
        return alignment.road().length();
    }

    /** How far along it each stretch ends. */
    double[] ends() {
        return ends.clone();
    }

    /** How many lanes it has {@code s} along it. */
    int lanes(final double s) {
        int k = 0;
        while (k < ends.length - 1 && s >= ends[k]) {
            k++;
        }
        return chain.ways().get(k).lanes();
    }

    /**
     * Which stretch ends at {@code place} on the map, if its lanes change there, by so much as {@code fewer} says one
     * way and by no more than {@code most}, and no road that leaves or joins there has that change for its own yet;
     * below nothing, none.
     */
    int change(final Trace.Place place, final boolean fewer, final int most) {
        final List<Way> ways = chain.ways();
        for (int k = 0; k + 1 < ends.length; k++) {
            if (!claimed[k] && ways.get(k).places().getLast().equals(place)) {
                final int change = ways.get(k + 1).lanes() - ways.get(k).lanes();
                return change != 0 && Math.abs(change) <= most && change < 0 == fewer ? k : -1;
            }
        }
        return -1;
    }

    /** Between where a stretch's end may be moved: past no other's, nor any place a road leaves or joins at. */
    double[] between(final int stretch) {
        double from = stretch == 0 ? 0 : ends[stretch - 1];
        double to = ends[stretch + 1];
        for (final double pin : pins) {
            if (pin <= ends[stretch]) {
                from = Math.max(from, pin);
            } else {
                to = Math.min(to, pin);
            }
        }
        return new double[] {from, to};
    }

    /** A road leaving or joining {@code at} along it, from how many lanes there are there now. */
    void pin(final double at) {
        pins.add(at);
    }

    /** One doing so no more. */
    void unpin(final double at) {
        pins.remove(at);
    }

    /** Its lanes changing after {@code stretch} changing at {@code at}, for a road that leaves or joins there. */
    void claim(final int stretch, final double at) {
        ends[stretch] = at;
        claimed[stretch] = true;
    }

    /** That change free again, for a road laid once more. */
    void release(final int stretch) {
        claimed[stretch] = false;
    }

    /** How far along it it is nearest to {@code place}, looked for near {@code about}. */
    double beside(final Trace.Place place, final double about) {
        double best = Math.clamp(about, 0, length());
        double reach = 40_000;
        for (double step = LOOK; step >= 1; step /= 8) {
            final double middle = best;
            double least = Double.POSITIVE_INFINITY;
            for (double s = Math.max(0, middle - reach); s <= Math.min(length(), middle + reach); s += step) {
                final Pose at = alignment.at(s);
                final double off = Math.hypot(at.x() - place.x(), at.z() - place.z());
                if (off < least) {
                    least = off;
                    best = s;
                }
            }
            reach = 2 * step;
        }
        return best;
    }

    /** How far to the right of its line {@code place} is, {@code s} along it. */
    double across(final Trace.Place place, final double s) {
        final Pose at = alignment.at(s);
        final double heading = Math.toRadians(at.heading());
        return (place.x() - at.x()) * Math.cos(heading) - (place.z() - at.z()) * Math.sin(heading);
    }
}
