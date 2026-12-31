package melons.innocent.road.tracing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Moving a loop nearer the places it is to pass, all of it at once, each time the way that brings it nearest of all the
 * ways what it is told by could be changed together (Levenberg's and Marquardt's method). Only how far aside of it a
 * place is counts, and not how far along; and that it comes round to where it began.
 *
 * @param places what it is to pass
 * @param reach  how far along it from where a place was last found it is looked for again, in centimetres
 * @param along  whether the places its bend is told at may move along it as well
 * @param evenly how much it counts that its bend changes at all, the more the shorter the way that takes: a map's
 *               places are drawn by hand, and a road drawn by them alone would twitch where the hand did
 * @param firm   how much more it counts than anything else that it comes round to itself, and heads as it did
 */
record LoopMoving(Trace places, double reach, boolean along, double evenly, double firm) {

    /** How long a radian of its heading is reckoned to be, in centimetres. */
    private static final double RADIAN = 1e4;
    /** How large a change of each kind is, that counts for as much as another: in centimetres, radians and bends. */
    private static final double TURN = 1e-3;
    private static final double BEND = 1e-6;
    private static final double LENGTH = 100;
    private static final double GOOD = 1e-3;

    /** A loop, how far aside of it each place is, how far along, and how far off it comes round. */
    record Fit(Tied tied, double[] aside, double[] along, double[] round, double[] changes) {

        /** How far off the furthest place is, in centimetres. */
        double furthest() {
            return Arrays.stream(aside).map(Math::abs).max().orElse(0);
        }

        private double squares() {
            return Arrays.stream(aside).map(one -> one * one).sum() + Arrays.stream(round).map(one -> one * one).sum()
                    + Arrays.stream(changes).map(one -> one * one).sum();
        }
    }

    /** {@code tied} as it is, each place looked for about so far along it. */
    Fit fit(final Tied tied, final double[] about) {
        final Walked walked = new Walked(tied.loop());
        final double[] aside = new double[about.length];
        final double[] along = new double[about.length];
        for (int k = 0; k < about.length; k++) {
            final Trace.Place place = places.places().get(k);
            final Loop.At at = walked.at(walked.nearest(place.x(), place.z(), about[k], reach));
            aside[k] = at.aside(place.x(), place.z());
            along[k] = at.along();
        }
        final Loop.At end = walked.at(walked.steps());
        return new Fit(tied, aside, along, new double[] {firm * (end.x() - tied.loop().x()), firm * (end.z() - tied
                .loop().z()), firm * RADIAN * Math.IEEEremainder(end.heading() - tied.loop().heading(), 2
                        * Math.PI)}, changes(tied.loop()));
    }

    /** What each piece's change of bend counts. */
    private double[] changes(final Loop loop) {
        return IntStream.range(0, loop.anchors().size()).mapToDouble(k -> evenly * (loop.bend(k + 1) - loop.bend(k))
                / Math.sqrt(loop.anchors().get(k).length())).toArray();
    }

    /** {@code fit} moved as near as it comes in so many {@code times}. */
    Fit nearest(final Fit fit, final int times) {
        Fit best = fit;
        double care = 1e-3;
        for (int time = 0; time < times; time++) {
            final double[][] sums = sums(best);
            boolean nearer = false;
            for (int attempt = 0; attempt < 8 && !nearer; attempt++) {
                final Fit moved = fit(best.tied().moved(step(sums, best.tied(), care)), best.along());
                if (moved.squares() < best.squares()) {
                    final double share = moved.squares() / best.squares();
                    best = moved;
                    care = Math.max(1e-9, care / 10);
                    nearer = true;
                    if (share > 1 - GOOD) {
                        return best;
                    }
                } else {
                    care *= 10;
                }
            }
            if (!nearer) {
                return best;
            }
        }
        return best;
    }

    private double scale(final int number, final int bends) {
        return number < 2 ? LENGTH : number == 2 ? TURN : number < 3 + bends ? BEND : LENGTH;
    }

    private double[] step(final double[][] sums, final Tied tied, final double care) {
        final int n = sums.length;
        final double[][] rows = new double[n][];
        for (int k = 0; k < n; k++) {
            rows[k] = sums[k].clone();
            rows[k][k] += care * (1 + rows[k][k]);
        }
        final int bends = tied.numbers().size();
        final double[] step = Arrays.copyOf(new Evened(rows).answers(), 3 + bends + tied.size());
        for (int k = 0; k < n; k++) {
            step[k] *= scale(k, bends);
        }
        return step;
    }

    /** What the best change of all is found by: a sum for each thing that may change, as far as its own count. */
    private double[][] sums(final Fit fit) {
        final double[][] ways = ways(fit);
        final int n = ways.length;
        final double[] misses = joined(joined(fit.aside(), fit.round()), fit.changes());
        final double[][] sums = new double[n][n + 1];
        IntStream.range(0, n).parallel().forEach(a -> {
            for (int b = 0; b <= a; b++) {
                sums[a][b] = product(ways[a], ways[b]);
            }
            sums[a][n] = -product(ways[a], misses);
        });
        return sums;
    }

    private double[] joined(final double[] one, final double[] other) {
        final double[] joined = Arrays.copyOf(one, one.length + other.length);
        System.arraycopy(other, 0, joined, one.length, other.length);
        return joined;
    }

    private double product(final double[] one, final double[] other) {
        double sum = 0;
        for (int k = 0; k < one.length; k++) {
            sum += one[k] * other[k];
        }
        return sum;
    }

    /** For everything that may change, how each miss changes with it. */
    private double[][] ways(final Fit fit) {
        final Tied tied = fit.tied();
        final Walked walked = new Walked(tied.loop());
        final int[] steps = Arrays.stream(fit.along()).mapToInt(along -> walked.step(along)).toArray();
        final List<Integer> numbers = tied.numbers();
        final int many = 3 + numbers.size() + (along ? tied.size() : 0);
        final double[][] ways = new double[many][];
        ways[0] = seen(walked, steps, walked.shifted(1, 0), 0, false);
        ways[1] = seen(walked, steps, walked.shifted(0, 1), 0, false);
        ways[2] = seen(walked, steps, walked.turned(), 0, false);
        for (int k = 0; k < tied.size(); k++) {
            if (along) {
                ways[3 + numbers.size() + k] = seen(walked, steps, walked.longer(k), 1, true);
            }
            if (tied.ties()[k] != Tied.STRAIGHT) {
                final int number = 3 + numbers.indexOf(tied.ties()[k]);
                final double[] more = seen(walked, steps, walked.bent(k), 0, true);
                ways[number] = ways[number] == null ? more : sum(ways[number], more);
            }
        }
        for (int k = 0; k < many; k++) {
            final double scale = scale(k, numbers.size());
            ways[k] = Arrays.stream(joined(ways[k], changing(fit, k, numbers))).map(one -> one * scale).toArray();
        }
        return ways;
    }

    /** How what the changes of bend count changes with what is changed {@code k}th. */
    private double[] changing(final Fit fit, final int k, final List<Integer> numbers) {
        final Tied tied = fit.tied();
        final double[] changing = new double[tied.size()];
        final int bend = k - 3;
        final int piece = bend - numbers.size();
        if (piece >= 0) {
            changing[piece] = -fit.changes()[piece] / (2 * tied.loop().anchors().get(piece).length());
        } else if (bend >= 0) {
            for (int j = 0; j < changing.length; j++) {
                final double each = evenly / Math.sqrt(tied.loop().anchors().get(j).length());
                changing[j] = (tied.ties()[(j + 1) % changing.length] == numbers.get(bend) ? each : 0)
                        - (tied.ties()[j] == numbers.get(bend) ? each : 0);
            }
        }
        return changing;
    }

    private double[] sum(final double[] one, final double[] other) {
        final double[] sum = new double[one.length];
        Arrays.setAll(sum, k -> one[k] + other[k]);
        return sum;
    }

    /** How the misses change where the places of the loop move so, and all of it is so much {@code longer}. */
    private double[] seen(final Walked walked, final int[] steps, final double[][] moved, final double longer,
                          final boolean round) {
        final List<Double> seen = new ArrayList<>();
        for (final int step : steps) {
            final double way = walked.at(step).heading();
            seen.add(moved[1][step] * Math.sin(way) - moved[0][step] * Math.cos(way));
        }
        // what moves its beginning moves its end as far, and says nothing of whether it comes round
        final int end = walked.steps();
        final Loop.At last = walked.at(end);
        final double x = round ? moved[0][end] + longer * Math.sin(last.heading()) : moved[0][end] - moved[0][0];
        final double z = round ? moved[1][end] + longer * Math.cos(last.heading()) : moved[1][end] - moved[1][0];
        seen.addAll(List.of(firm * x, firm * z, round ? firm * RADIAN * (moved[2][end] + longer * last.bend()) : 0));
        return seen.stream().mapToDouble(one -> one).toArray();
    }
}
