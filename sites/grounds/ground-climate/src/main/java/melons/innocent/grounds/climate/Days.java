package melons.innocent.grounds.climate;

/**
 * The days of a month, which are not all as warm as its mean: some are over any one warmth in it, and some under.
 *
 * @param mean their mean, in degrees Celsius
 */
record Days(double mean) {

    /** How many a month has. */
    static final double ALL = 365.25 / Month.ALL;
    /** How far they are from their mean, in degrees, and what makes a bell's sum of a simple curve. */
    private static final double SPREAD = 4.5;
    private static final double BELL = 1.702;

    /** What part of them is under so many degrees, from none to one. */
    double under(final double degrees) {
        return 1 / (1 + Math.exp(-BELL * (degrees - mean) / SPREAD));
    }

    /** By how much a day is warmer than so many degrees, on the mean of them all, a colder one by nothing. */
    double warmer(final double than) {
        return SPREAD / BELL * Math.log1p(Math.exp(BELL * (mean - than) / SPREAD));
    }

    /** By how much a day is colder than so many degrees, on the mean of them all, a warmer one by nothing. */
    double colder(final double than) {
        return SPREAD / BELL * Math.log1p(Math.exp(BELL * (than - mean) / SPREAD));
    }
}
