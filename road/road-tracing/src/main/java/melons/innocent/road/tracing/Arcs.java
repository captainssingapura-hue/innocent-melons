package melons.innocent.road.tracing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A line being fitted: where it starts, and curvature after curvature, each so long, eased from one to the next. Held
 * as numbers, for the fitting to move: its start's place and heading, and a curvature and a length for each piece.
 *
 * @param start   across, along, and its heading in radians
 * @param bends   each piece's curvature
 * @param lengths each piece's length
 * @param held    whether each piece's curvature is to be kept as it is: a straight, or one already settled
 * @param easing  how long each change takes
 */
record Arcs(double[] start, double[] bends, double[] lengths, boolean[] held, Easing easing) {

    /** How far apart the places looked at along it are, at most. */
    private static final double STEP = 500;

    /** How many pieces there are. */
    int pieces() {
        return bends.length;
    }

    /** How long it is. */
    double length() {
        return Arrays.stream(lengths).sum();
    }

    /** Where each piece ends but the last, and how long the change there takes. */
    double[][] changes() {
        final double[][] changes = new double[bends.length - 1][];
        double end = 0;
        for (int k = 0; k < changes.length; k++) {
            end += lengths[k];
            changes[k] = new double[] {end, easing.length(bends[k], bends[k + 1])};
        }
        return changes;
    }

    /** Places evenly along it: across, along, heading and how far along. */
    double[][] line() {
        final double[][] changes = changes();
        final int steps = (int) Math.max(1, Math.ceil(length() / STEP));
        final double step = length() / steps;
        final double[][] line = new double[steps + 1][];
        line[0] = new double[] {start[0], start[1], start[2], 0};
        for (int k = 0; k < steps; k++) {
            final double[] at = line[k];
            final double s = k * step;
            final double middle = start[2] + turned(changes, s + step / 2);
            final double next = start[2] + turned(changes, s + step);
            line[k + 1] = new double[] {
                at[0] + step * (Math.sin(at[2]) + 4 * Math.sin(middle) + Math.sin(next)) / 6,
                at[1] + step * (Math.cos(at[2]) + 4 * Math.cos(middle) + Math.cos(next)) / 6, next, s + step};
        }
        return line;
    }

    /** How far round it has turned {@code s} along it. */
    private double turned(final double[][] changes, final double s) {
        double turned = bends[0] * s;
        for (int k = 0; k < changes.length; k++) {
            final double change = bends[k + 1] - bends[k];
            final double begins = changes[k][0] - changes[k][1] / 2;
            if (s >= changes[k][0] + changes[k][1] / 2) {
                turned += change * (s - changes[k][0]);
            } else if (s > begins) {
                turned += change * (s - begins) * (s - begins) / (2 * changes[k][1]);
            }
        }
        return turned;
    }

    /** It with every piece gentler than {@code radius} made straight and held so. */
    Arcs straightened(final double radius) {
        final double[] bent = bends.clone();
        final boolean[] straight = held.clone();
        for (int k = 0; k < bent.length; k++) {
            if (!held[k] && Math.abs(bent[k]) < 1 / radius) {
                bent[k] = 0;
                straight[k] = true;
            }
        }
        return new Arcs(start, bent, lengths, straight, easing);
    }

    /** The numbers that may be moved: its start's, if it is {@code loose}, and each piece's, scaled alike. */
    double[] numbers(final boolean loose) {
        final List<Double> numbers = new ArrayList<>();
        if (loose) {
            numbers.addAll(List.of(start[0], start[1], start[2] * Scale.HEADING));
        }
        for (int k = 0; k < bends.length; k++) {
            if (!held[k]) {
                numbers.add(bends[k] * Scale.BEND);
            }
            numbers.add(lengths[k]);
        }
        return numbers.stream().mapToDouble(n -> n).toArray();
    }

    /** It with its numbers moved to {@code numbers}. */
    Arcs moved(final double[] numbers, final boolean loose) {
        int at = 0;
        final double[] from = start.clone();
        if (loose) {
            from[0] = numbers[at++];
            from[1] = numbers[at++];
            from[2] = numbers[at++] / Scale.HEADING;
        }
        final double[] bent = bends.clone();
        final double[] lasting = lengths.clone();
        for (int k = 0; k < bent.length; k++) {
            if (!held[k]) {
                bent[k] = numbers[at++] / Scale.BEND;
            }
            lasting[k] = numbers[at++];
        }
        return new Arcs(from, bent, lasting, held, easing);
    }

    /** What makes a heading and a curvature as large as the centimetres they are moved beside. */
    private static final class Scale {
        static final double HEADING = 1e5;
        static final double BEND = 1e9;

        private Scale() {
        }
    }
}
