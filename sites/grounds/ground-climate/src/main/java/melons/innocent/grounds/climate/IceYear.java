package melons.innocent.grounds.climate;

import java.util.stream.IntStream;

/**
 * A year of ice on still water, day by day, by the rule of degree-days: ice is as thick as the root of all the cold it
 * has had, since it is itself what keeps the cold from the water, and thaws by so much for every degree of a day over
 * freezing. Before there is any the water has to be cooled, and the deeper it is the longer that takes, so that a deep
 * lake freezes weeks after a pond, or not at all.
 *
 * <p>The figures are chosen: by theory alone the root is taken 3.5 times, and ice under snow grows more slowly.
 *
 * @param climate the climate
 */
record IceYear(Climate climate) {

    /** How thick ice is at the most, in centimetres. */
    static final double LASTING = 300;

    /** How thick a degree-day of cold makes it, in centimetres; more of them by their root. */
    private static final double GROWS = 2.2;
    /** How much of it a degree-day of warmth thaws, in centimetres. */
    private static final double THAWS = 0.9;
    /** How many degree-days of cold each metre of the water's depth takes to be cooled for ice. */
    private static final double HOLDS = 5;
    /** So many years are gone through that ice which lasts is as thick as it comes to be. */
    private static final int YEARS = 6;
    private static final int DAYS = 365;
    private static final int HALF = Month.ALL / 2;

    /** How thick it is on every day after the middle of January, on water so deep, so high over the sea, in metres. */
    double[] days(final double high, final double deep) {
        final double colder = new Warmth(0, climate.high()).at(high);
        final double[] warm = IntStream.range(0, DAYS).mapToDouble(day -> climate.warm().since((double) day * Month.ALL
                / DAYS) + colder).toArray();
        final double most = HOLDS * deep;
        final double[] thick = new double[DAYS];
        double heat = most;
        double ice = 0;
        // from the warmest time or the coldest, whichever half a year after January is: the first year is not kept
        for (int gone = 0; gone < YEARS * DAYS; gone++) {
            final int day = (gone + HALF * DAYS / Month.ALL) % DAYS;
            final double now = warm[day];
            if (ice == 0) {
                heat = Math.min(most, heat + now);
            }
            if (ice > 0 || heat <= 0) {
                ice = now < 0 ? Math.min(LASTING, Math.sqrt(ice * ice - GROWS * GROWS * now)) : Math.max(0, ice - THAWS
                        * now);
                heat = 0;
            }
            thick[day] = ice;
        }
        return thick;
    }

    /** How thick it is in the middle of a month. */
    double thick(final Month month, final double high, final double deep) {
        return days(high, deep)[(month.number() - 1) * DAYS / Month.ALL];
    }
}
