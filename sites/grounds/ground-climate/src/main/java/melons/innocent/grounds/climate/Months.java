package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A figure that goes up and down over the year, as it is in January and in July: what the months between have goes from
 * the one to the other as the days grow longer and shorter.
 */
public record Months(double january, double july) implements Scalar {

    /** It in a month. */
    public double in(final Month month) {
        return since(month.number() - 1);
    }

    /** It so many months, and parts of one, after the middle of January. */
    double since(final double months) {
        final double round = 2 * Math.PI * months / Month.ALL;
        return (january + july) / 2 + (january - july) / 2 * Math.cos(round);
    }

    /** So much more in every month. */
    Months more(final double by) {
        return new Months(january + by, july + by);
    }

    /** So many times as much in every month. */
    Months times(final double as) {
        return new Months(january * as, july * as);
    }
}
