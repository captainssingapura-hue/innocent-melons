package melons.innocent.road.tracing;

import hue.captains.singapura.tao.ontology.Scalar;
import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Makes how high the land is along a road that comes round to where it began into how the road rises and falls: a slope
 * told at as few places as will do, changing evenly from each to the next, and coming round as high as it began. What
 * stands up out of the land for a short way, as woods and houses do in heights that were measured from above, counts
 * for little.
 *
 * @param within how far off the evened land the road may lie, in centimetres
 * @param first  how far apart its slope is told at first, in centimetres: over less no hill is taken for one
 */
public record LoopRise(double within, double first) implements StatelessFunctionalObject {

    /** How far off a height is, in centimetres, that counts for half of what it says and no more. */
    private static final double ODD = 60;
    private static final int TIMES = 30;
    /** How much it counts that it comes round as high as it began. */
    private static final double ROUND = 1e4;
    /** How much it counts that its slope changes, a share of one for a centimetre. */
    private static final double EVENLY = 5e6;
    /** So long is told for one in what is solved, in centimetres, for its numbers to be of one size. */
    private static final double LONG = 1_000;

    /**
     * A place where the slope is told.
     *
     * @param along how far along the road, in centimetres
     * @param slope how steeply it rises there, up for a way along
     */
    public record Told(double along, double slope) implements Scalar {
    }

    /**
     * How a road rises.
     *
     * @param high   how high it begins
     * @param told   its slope, place after place, from its beginning on; after the last it comes to the first again
     * @param length how long it is
     */
    public record Rising(double high, List<Told> told, double length) implements Scalar {

        public Rising {
            told = List.copyOf(told);
        }

        /** How high it is {@code s} along. */
        public double high(final double s) {
            double high = this.high;
            for (int k = 0; k < told.size() && told.get(k).along() < s; k++) {
                final double from = told.get(k).along();
                final double to = k + 1 < told.size() ? told.get(k + 1).along() : length;
                final double slope = told.get(k).slope();
                final double on = Math.min(s, to) - from;
                high += on * (slope + (told.get((k + 1) % told.size()).slope() - slope) * on / (to - from) / 2);
            }
            return high;
        }

        /** The steepest it is anywhere, up or down. */
        public double steepest() {
            return told.stream().mapToDouble(one -> Math.abs(one.slope())).max().orElse(0);
        }
    }

    /** {@code heights} are the land's, evenly apart along a road so long, the first where it begins. */
    public Rising over(final double[] heights, final double length) {
        final int many = (int) Math.round(length / first);
        final double[] places = IntStream.range(0, many).mapToDouble(k -> k * length / many).toArray();
        double[] counts = new double[heights.length];
        Arrays.fill(counts, 1);
        Rising evened = fitted(heights, counts, places, length);
        for (int time = 0; time < TIMES; time++) {
            final double[] now = highs(evened, heights.length);
            counts = IntStream.range(0, heights.length).mapToDouble(k -> 1 / (1 + Math.pow((heights[k] - now[k]) / ODD,
                    2))).toArray();
            evened = fitted(heights, counts, places, length);
        }
        return fewer(evened, highs(evened, heights.length), places);
    }

    private double[] highs(final Rising rising, final int many) {
        return IntStream.range(0, many).mapToDouble(k -> rising.high(k * rising.length() / many)).toArray();
    }

    private Rising fewer(final Rising from, final double[] heights, final double[] all) {
        final double[] alike = new double[heights.length];
        Arrays.fill(alike, 1);
        Rising rising = from;
        double[] places = all;
        for (boolean again = true; again;) {
            again = false;
            Optional<Rising> best = Optional.empty();
            double least = within;
            // the beginning stays, for what goes round has to be told from somewhere
            for (int k = 1; k < places.length; k++) {
                final Rising tried = fitted(heights, alike, without(places, k), from.length());
                final double[] now = highs(tried, heights.length);
                final double off = IntStream.range(0, now.length).mapToDouble(j -> Math.abs(now[j] - heights[j])).max()
                        .orElse(0);
                if (off < least) {
                    least = off;
                    best = Optional.of(tried);
                }
            }
            if (best.isPresent()) {
                rising = best.get();
                places = rising.told().stream().mapToDouble(Told::along).toArray();
                again = places.length > 2;
            }
        }
        return rising;
    }

    private double[] without(final double[] places, final int gone) {
        return IntStream.range(0, places.length).filter(k -> k != gone).mapToDouble(k -> places[k]).toArray();
    }

    /** The one nearest {@code heights}, each counting as much as is said, its slope told at {@code places}. */
    private Rising fitted(final double[] heights, final double[] counts, final double[] places, final double length) {
        final int n = places.length;
        final double[][] sums = new double[n + 1][n + 2];
        final double[] ways = new double[n + 1];
        for (int at = 0; at < heights.length; at++) {
            ways(places, length, at * length / heights.length, ways);
            added(sums, ways, heights[at], counts[at]);
        }
        ways(places, length, length, ways);
        ways[n] = 0;
        added(sums, ways, 0, ROUND);
        for (int k = 0; k < n; k++) {
            Arrays.fill(ways, 0);
            final double wide = ((k + 1 < n ? places[k + 1] : length) - places[k]) / LONG;
            ways[k] = -1 / Math.sqrt(wide);
            ways[(k + 1) % n] += 1 / Math.sqrt(wide);
            added(sums, ways, 0, EVENLY / LONG / LONG);
        }
        final double[] answers = new Evened(sums).answers();
        final List<Told> told = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            told.add(new Told(places[k], answers[k] / LONG));
        }
        // so little is it still off that all of it takes its share of that
        final double off = (new Rising(0, told, length).high(length)) / length;
        told.replaceAll(one -> new Told(one.along(), one.slope() - off));
        return new Rising(answers[n], told, length);
    }

    /** How much higher it is {@code s} along for each slope being one more, and for beginning one higher. */
    private void ways(final double[] places, final double length, final double s, final double[] ways) {
        Arrays.fill(ways, 0);
        ways[places.length] = 1;
        for (int k = 0; k < places.length && places[k] < s; k++) {
            final double wide = (k + 1 < places.length ? places[k + 1] : length) - places[k];
            final double on = Math.min(s - places[k], wide);
            final double next = on * on / wide / 2;
            ways[k] += (on - next) / LONG;
            ways[(k + 1) % places.length] += next / LONG;
        }
    }

    private void added(final double[][] sums, final double[] ways, final double comes, final double counts) {
        for (int a = 0; a < ways.length; a++) {
            if (ways[a] != 0) {
                for (int b = 0; b < ways.length; b++) {
                    sums[a][b] += counts * ways[a] * ways[b];
                }
                sums[a][ways.length] += counts * ways[a] * comes;
            }
        }
    }
}
