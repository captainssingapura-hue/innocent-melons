package melons.innocent.frame.truck.spec;

/** How long a truck's cab is: for a day's work, or with a box behind it to sleep in. */
public enum CabKind {
    /** Ends behind the seats. */
    DAY("day cab", 0),
    /** Goes on behind them with a bed, 60 in as such boxes are counted; as much longer as its maker prints. */
    SLEEPER("sleeper cab", 130);

    private final String title;
    private final double longer;

    CabKind(final String title, final double longer) {
        this.title = title;
        this.longer = longer;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** How much further back it goes than a day cab, in centimetres. */
    public double longer() {
        return longer;
    }
}
