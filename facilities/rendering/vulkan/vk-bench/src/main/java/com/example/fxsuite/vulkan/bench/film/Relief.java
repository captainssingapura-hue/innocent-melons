package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

/**
 * How high the land is round where what a film is of goes, as a map has it: at points evenly spaced, across
 * the world and along it. In centimetres.
 *
 * @param left  how far across the world the first of a row is
 * @param near  how far along it the first row is
 * @param apart how far apart they are, both ways
 * @param wide  how many are in a row
 * @param highs how high each is, row by row
 */
public record Relief(double left, double near, double apart, int wide, List<Double> highs) {

    /** From how high what is under a point is looked for: over any land. */
    private static final double OVER = 2_000_000;
    /** How far round where it goes there is a map, at least, and as a share of how far it goes. */
    private static final double ROUND = 30_000;
    private static final double SHARE = 0.25;

    public Relief {
        highs = List.copyOf(highs);
        if (wide < 2 || highs.size() < 2 * wide || highs.size() % wide != 0) {
            throw new IllegalArgumentException("a map has two rows or more, of two or more: " + wide);
        }
    }

    /** As high as {@code under} says, {@code wide} points across and as many along, round all of {@code trace}. */
    public Relief(final Trace trace, final ToDoubleFunction<Vec3> under, final int wide) {
        this(new Square(trace), under, wide);
    }

    private Relief(final Square square, final ToDoubleFunction<Vec3> under, final int wide) {
        this(square.left, square.near, square.across / (wide - 1), wide, square.highs(under, wide));
    }

    /** How many rows there are. */
    public int deep() {
        return highs.size() / wide;
    }

    /** How high it is under {@code at}, or under the nearest to it that is on the map. */
    public double under(final Vec3 at) {
        final double across = Math.clamp((at.x() - left) / apart, 0, wide - 1.0);
        final double along = Math.clamp((at.z() - near) / apart, 0, deep() - 1.0);
        final int column = Math.min((int) across, wide - 2);
        final int row = Math.min((int) along, deep() - 2);
        final double here = between(high(column, row), high(column + 1, row), across - column);
        return between(here, between(high(column, row + 1), high(column + 1, row + 1), across - column), along - row);
    }

    /** How high the point numbered {@code column} of the row numbered {@code row} is. */
    public double high(final int column, final int row) {
        return highs.get(row * wide + column);
    }

    private double between(final double one, final double other, final double share) {
        return one + (other - one) * share;
    }

    /** The square of the world that is mapped. */
    private static final class Square {

        private final double left;
        private final double near;
        private final double across;

        private Square(final Trace trace) {
            final List<Vec3> all = trace.moments().stream().map(Trace.Moment::middle).toList();
            final double least = all.stream().mapToDouble(Vec3::x).min().orElseThrow();
            final double most = all.stream().mapToDouble(Vec3::x).max().orElseThrow();
            final double nearest = all.stream().mapToDouble(Vec3::z).min().orElseThrow();
            final double furthest = all.stream().mapToDouble(Vec3::z).max().orElseThrow();
            final double goes = Math.max(most - least, furthest - nearest);
            this.across = goes + 2 * Math.max(ROUND, SHARE * goes);
            this.left = (least + most - across) / 2;
            this.near = (nearest + furthest - across) / 2;
        }

        private List<Double> highs(final ToDoubleFunction<Vec3> under, final int wide) {
            final double apart = across / (wide - 1);
            return IntStream.range(0, wide * wide).mapToObj(point -> {
                final double high = under.applyAsDouble(new Vec3(left + point % wide * apart, OVER, near + point / wide
                        * apart));
                return Double.isFinite(high) ? high : 0;
            }).toList();
        }
    }
}
