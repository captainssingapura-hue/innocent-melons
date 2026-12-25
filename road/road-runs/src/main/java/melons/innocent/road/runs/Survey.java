package melons.innocent.road.runs;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * A line on the ground as it lies on a land, from its first point on: how far along each of its places is and how
 * high the land is there. The land is whatever says a height, in metres, of a spot so far east and north; the line is
 * its points in metres east and north, taken a place every so often.
 *
 * @param along how far along each place is, in metres, the first at nothing
 * @param high  how high the land is at each, in metres
 */
public record Survey(List<Double> along, List<Double> high) implements Scalar {

    public Survey {
        along = List.copyOf(along);
        high = List.copyOf(high);
        if (along.size() != high.size() || along.size() < 2) {
            throw new IllegalArgumentException("a survey has a height to each place, and two places at least");
        }
    }

    /** The line through the points so far {@code east} and {@code north}, on {@code land}, a place every 10 m. */
    public Survey(final double[] east, final double[] north, final DoubleBinaryOperator land) {
        this(new Walked(east, north, land, 10));
    }

    private Survey(final Walked walked) {
        this(walked.along(), walked.high());
    }

    /** A line gone along a place at a time. */
    private record Walked(List<Double> along, List<Double> high) {

        Walked(final double[] east, final double[] north, final DoubleBinaryOperator land, final double apart) {
            this(new ArrayList<>(), new ArrayList<>());
            double gone = 0;
            for (int at = 1; at < east.length; at++) {
                final double run = Math.hypot(east[at] - east[at - 1], north[at] - north[at - 1]);
                final int pieces = Math.max(1, (int) Math.ceil(run / apart));
                for (int piece = at == 1 ? 0 : 1; piece <= pieces; piece++) {
                    final double share = (double) piece / pieces;
                    along.add(gone + run * share);
                    high.add(land.applyAsDouble(east[at - 1] + (east[at] - east[at - 1]) * share, north[at - 1]
                            + (north[at] - north[at - 1]) * share));
                }
                gone += run;
            }
        }
    }

    /** How long it is, seen from above, in metres. */
    public double length() {
        return along.getLast();
    }

    /** How high it begins and how high it ends. */
    public double top() {
        return high.getFirst();
    }

    public double foot() {
        return high.getLast();
    }

    /** How steeply it falls from its beginning to its end, in percent; less than nothing if it rises. */
    public double falls() {
        return 100 * (top() - foot()) / length();
    }

    /** How steeply it falls at its steepest over any {@code span} metres of it, in percent. */
    public double steepest(final double span) {
        double steepest = -Double.MAX_VALUE;
        int ahead = 0;
        for (int at = 0; at < along.size(); at++) {
            while (ahead < along.size() - 1 && along.get(ahead) - along.get(at) < span) {
                ahead++;
            }
            if (along.get(ahead) - along.get(at) >= span * 0.5) {
                steepest = Math.max(steepest, 100 * (high.get(at) - high.get(ahead)) / (along.get(ahead)
                        - along.get(at)));
            }
        }
        return steepest == -Double.MAX_VALUE ? falls() : steepest;
    }

    /** How much it climbs in all, going down it, in metres: every rise from a place to the next, added up. */
    public double climbs() {
        double climbs = 0;
        for (int at = 1; at < high.size(); at++) {
            climbs += Math.max(0, high.get(at) - high.get(at - 1));
        }
        return climbs;
    }
}
