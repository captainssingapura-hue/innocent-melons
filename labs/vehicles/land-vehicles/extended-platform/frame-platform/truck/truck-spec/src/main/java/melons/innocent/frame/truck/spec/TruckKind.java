package melons.innocent.frame.truck.spec;



/**
 * What a truck is for: all the same parts but for how long its frame is, and what is over its driven axles.
 *
 * <p>The tractor's figures are its maker's. The rigid's are those of a truck of the same make offered for sale, also
 * with two driven axles on air springs: 270 in from the front axle to the middle of those, and 288 of frame behind the
 * cab, just what a body 24 ft long wants. Where its cab ends is chosen, as for one without a bed, and so how far the
 * rails go on behind the last axle: 209, where another maker allows 268 to 308 on its long rigids.
 */
public enum TruckKind {
    /** Draws a trailer. */
    TRACTOR("road tractor", 587.5, new TruckTail()),
    /** Carries a body of its own. */
    RIGID("rigid truck", 685.8, new TruckTail(209, false));

    private static final double SPREAD = 129.5;

    private final String title;
    private final double wheelbase;
    private final TruckTail tail;

    TruckKind(final String title, final double wheelbase, final TruckTail tail) {
        this.title = title;
        this.wheelbase = wheelbase;
        this.tail = tail;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** How far behind the front axle the middle of its driven ones is, in centimetres. */
    public double wheelbase() {
        return wheelbase;
    }

    /** How far apart those are. */
    public double spread() {
        return SPREAD;
    }

    /** What its frame is behind them. */
    public TruckTail tail() {
        return tail;
    }
}
