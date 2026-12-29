package melons.innocent.grounds.real;

/**
 * The kinds of rock a land may be of, each with how steep a slope of it is before it stands bare: what is stated of a
 * place, by its region or by itself, for the one rule of {@link BareRock}. Steepness is in degrees, as it comes out of
 * heights some 30 m apart, which have a cliff gentler than it is.
 */
public enum Stone {

    /** Nothing said: only what is a cliff in the heights themselves is bare, as {@link Sampled} has it. */
    UNSAID(90, 90),

    /**
     * Granite, and gneiss as old and as hard. It breaks along joints far apart, makes soil slowly and sheds it in
     * slabs, so its steep faces are bare. In the Sierra Nevada a slope over 42 degrees is bedrock; that is taken for
     * slopes the map has as woods. Where it has none there is less to hold the soil, and it is taken 4 degrees less,
     * which is chosen.
     */
    GRANITE(38, 42);

    private final double open;
    private final double wooded;

    Stone(final double open, final double wooded) {
        this.open = open;
        this.wooded = wooded;
    }

    /** How steep, in degrees, a middling slope of it is that stands half bare, under woods or with none on it. */
    double bares(final boolean woods) {
        return woods ? wooded : open;
    }
}
