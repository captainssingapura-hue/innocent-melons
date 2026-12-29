package melons.innocent.earth.climates;

import melons.innocent.earth.studies.Climate;
import melons.innocent.grounds.climate.Months;

/**
 * What a region's climate comes to at a spot in it. A region says a January at its two ends, and what falls in a year:
 * so January goes evenly from the one end to the other, and as much is taken to fall in every month, which is too much
 * for winter wherever winters are dry. It is said no more closely than a region is known: to a tenth of a degree, ten
 * metres and a millimetre.
 *
 * @param of      the region's climate
 * @param reaches where it reaches, its warmth being that of its lower ground
 */
record RegionClimate(Climate of, Reaches reaches) {

    private static final double MONTHS = 12;

    /** That so many degrees north. */
    melons.innocent.grounds.climate.Climate at(final double north) {
        final double length = Math.max(reaches.north() - reaches.south(), 1e-9);
        final double up = Math.clamp((north - reaches.south()) / length, 0, 1);
        final double january = to(0.1, of.south() + up * (of.north() - of.south()));
        final double falls = to(1, of.rain() / MONTHS);
        return new melons.innocent.grounds.climate.Climate(new Months(january, of.july()), to(10, reaches.low()),
                new Months(falls, falls));
    }

    private double to(final double nearest, final double figure) {
        final double each = 1 / nearest;
        return Math.round(figure * each) / each;
    }
}
