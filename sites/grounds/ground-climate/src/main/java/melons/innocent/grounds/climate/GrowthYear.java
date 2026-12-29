package melons.innocent.grounds.climate;

/**
 * How a year goes for what grows, by the rule of degree-days.
 *
 * @param climate the climate
 */
record GrowthYear(Climate climate) {

    /** Over how many degrees things grow, and under how many a day counts as cold. */
    private static final double GROWS = 5;
    private static final double COLD = 15;
    /** How many months after the middle of the warmest leaves begin to go: from the beginning of the second on. */
    private static final int GOES = 2;
    private static final int HALF = Month.ALL / 2;

    YearSoFar in(final Month month) {
        final int warmest = climate.warm().january() > climate.warm().july() ? 1 : 1 + HALF;
        final int since = Math.floorMod(month.number() - warmest, Month.ALL);
        final boolean going = since >= GOES && since <= HALF;
        return new YearSoFar(going, new ByHeight(high -> warmth(warmest, going ? GOES : since, going, high)),
                new ByHeight(high -> under(COLD, warmest, going ? since : HALF, high)),
                new ByHeight(high -> under(GROWS, warmest, going ? since : HALF, high)));
    }

    /** From the middle of the coldest month to the middle of one so long after the warmest; or to its beginning. */
    private double warmth(final int warmest, final int since, final boolean whole, final double high) {
        final int to = (since + HALF) % Month.ALL;
        double all = 0;
        for (int one = 0; one <= to; one++) {
            final double part = one == 0 ? 0.5 : one < to ? 1 : whole ? 0 : 0.5;
            all += part * Days.ALL * days(warmest + HALF + one, high).warmer(GROWS);
        }
        return all;
    }

    /** How much colder than so many degrees, from when leaves begin to go to so long after the warmest month. */
    private double under(final double degrees, final int warmest, final int since, final double high) {
        double all = 0;
        for (int one = GOES; one <= since; one++) {
            all += (one < since ? 1 : 0.5) * Days.ALL * days(warmest + one, high).colder(degrees);
        }
        return all;
    }

    private Days days(final int month, final double high) {
        final Month it = new Month(Math.floorMod(month - 1, Month.ALL) + 1);
        return new Days(new Warmth(climate.warm().in(it), climate.high()).at(high));
    }
}
