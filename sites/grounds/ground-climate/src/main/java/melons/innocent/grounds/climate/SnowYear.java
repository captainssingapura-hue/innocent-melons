package melons.innocent.grounds.climate;

/**
 * A year of snow at any height, by the rule of degree-days: what falls lies where it is cold enough, and melts by so
 * much for every degree of every day over freezing. The days of a month are not all as warm as its mean, so some of
 * what falls about freezing is snow and some is rain, and a little melts in a cold month too. Where more falls in a
 * year than melts, snow lies all year.
 *
 * @param climate the climate
 */
record SnowYear(Climate climate) {

    /** How deep snow is said to be where it lies all year, in centimetres. */
    static final double LASTING = 500;

    private static final double DAYS = 365.25 / Month.ALL;
    /** What melts for each degree of a day over freezing, in millimetres of water: 2 to 6 is usual. */
    private static final double MELTS = 4;
    /** How warm it is when as much falls as snow as does as rain. */
    private static final double SNOWS = 1;
    /** How far the days of a month are from its mean, in degrees, and what makes a bell's sum of a simple curve. */
    private static final double SPREAD = 4.5;
    private static final double BELL = 1.702;
    /** How many centimetres deep a millimetre of water lies, as snow that has settled. */
    private static final double SETTLED = 1 / 3.0;

    /** How deep it lies in the middle of a month so many metres over the sea, in centimetres. */
    double deep(final Month month, final double high) {
        final double[] change = new double[Month.ALL];
        for (int one = 0; one < Month.ALL; one++) {
            change[one] = change(new Month(one + 1), high);
        }
        final double first = gone(change, 0, Month.ALL, false);
        final double second = gone(change, first, Month.ALL, false);
        // what is left after one year is left after every one, unless it only ever grows
        return second > first + 1e-6 ? LASTING : Math.min(LASTING, SETTLED * gone(change, second, month.number(),
                true));
    }

    /** What part of all that falls in a month falls as snow there, from none to one. */
    double asSnow(final Month month, final double high) {
        return 1 / (1 + Math.exp(-BELL * (SNOWS - warm(month, high)) / SPREAD));
    }

    /** What lies after so many months, {@code lying} at the year's beginning; or in the {@code middle} of the last. */
    private double gone(final double[] change, final double lying, final int months, final boolean middle) {
        double now = lying;
        for (int one = 0; one < months; one++) {
            now = Math.max(0, now + change[one] / 2);
            if (!middle || one + 1 < months) {
                now = Math.max(0, now + change[one] / 2);
            }
        }
        return now;
    }

    /** By how much more falls in a month than could melt in it, in millimetres of water; or less. */
    private double change(final Month month, final double high) {
        final double over = SPREAD / BELL * Math.log1p(Math.exp(BELL * warm(month, high) / SPREAD));
        return climate.falls().in(month) * asSnow(month, high) - MELTS * DAYS * over;
    }

    private double warm(final Month month, final double high) {
        return new Warmth(climate.warm().in(month), climate.high()).at(high);
    }
}
