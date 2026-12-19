package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.VerticalCurve;

import java.util.ArrayList;
import java.util.List;

/**
 * How a road rises to where it is to be, and goes down again: by slopes no steeper than is said, each change of slope
 * over as long as its speed asks, once and never more often than it must. Part of making a specification.
 *
 * @param speed how fast the road is driven, in km/h
 * @param steep how steep it may be, in percent
 */
public record Profile(double speed, double steep) implements Scalar {

    private static final double PERCENT = 100;
    private static final VerticalCurve MANY = new VerticalCurve(new Grade(0), new Grade(PERCENT));
    /** How much longer a change of slope is made than it must be. */
    private static final double EASY = 1.05;
    private static final double LESS = 0.97;

    /**
     * A stretch that a road is level along.
     *
     * @param up   how high, in centimetres
     * @param from how far along the road it begins
     * @param to   and ends
     */
    public record Held(double up, double from, double to) implements Scalar {
    }

    /** Level along each of {@code held}, one after another, and rising or falling half way between each two. */
    public List<Step> along(final List<Held> held, final double length) {
        final List<Step> steps = new ArrayList<>();
        double gone = 0;
        for (int k = 1; k < held.size(); k++) {
            final Held one = held.get(k - 1);
            final Held next = held.get(k);
            final List<Step> rising = one.up() == next.up() ? List.of() : level(one.up(), 0, next.up());
            final double spare = next.from() - one.to() - all(rising);
            if (spare < 0) {
                throw new IllegalArgumentException("it cannot go from " + one + " to " + next + ": " + -spare / PERCENT
                        + " m too little");
            }
            final double begun = one.to() + spare / 2;
            steps.add(new Step(begun - gone, 0));
            steps.addAll(rising);
            gone = begun + all(rising);
        }
        steps.add(new Step(length - gone, 0));
        return steps;
    }

    /** Along {@code road} from how it begins, level at {@code high} as far as may be, to {@code up} and so steep. */
    public List<Step> over(final Trace road, final double high, final double up, final double slope) {
        return over(road.from().at().up(), road.from().slope().percent(), high, up, slope, road.length());
    }

    /** Level at {@code high} as far as may be, from {@code up} high and {@code slope} steep to such another end. */
    List<Step> over(final double up, final double slope, final double high, final double to, final double last,
                    final double length) {
        final List<Step> rising = level(up, slope, high);
        final List<Step> falling = back(level(to, -last, high), last);
        final double between = length - all(rising) - all(falling);
        if (between < 0) {
            throw new IllegalArgumentException("it cannot rise to " + high / PERCENT + " m and come down again in "
                    + length / PERCENT + " m: that takes " + (length - between) / PERCENT);
        }
        final List<Step> steps = new ArrayList<>(rising);
        steps.add(new Step(between, 0));
        steps.addAll(falling);
        return steps;
    }

    private double all(final List<Step> steps) {
        double all = 0;
        for (final Step step : steps) {
            all += step.length();
        }
        return all;
    }

    /** From {@code up} high and {@code slope} steep to level at {@code high}. */
    private List<Step> level(final double up, final double slope, final double high) {
        final double sign = high >= up ? 1 : -1;
        // less steep, until there is room for both its changes of slope
        for (double by = steep; by > 0.01; by *= LESS) {
            final double in = change(slope, sign * by);
            final double out = change(sign * by, 0);
            final double rise = (high - up) * PERCENT - in * (slope + sign * by) / 2 - out * sign * by / 2;
            if (rise * sign >= 0) {
                return List.of(new Step(in, sign * by), new Step(rise / (sign * by), sign * by), new Step(out, 0));
            }
        }
        return List.of(new Step(change(slope, 0), 0));
    }

    /** {@code steps} gone back along, from level to {@code last}. */
    private List<Step> back(final List<Step> steps, final double last) {
        final List<Step> back = new ArrayList<>();
        for (int k = steps.size() - 1; k >= 0; k--) {
            back.add(new Step(steps.get(k).length(), k == 0 ? last : -steps.get(k - 1).to()));
        }
        return back;
    }

    /** How long a change of slope is to be. */
    private double change(final double one, final double other) {
        final Design design = new Design(speed, 1);
        return EASY * Math.abs(other - one) / PERCENT * (other > one ? MANY.sag(design) : MANY.crest(design));
    }
}
