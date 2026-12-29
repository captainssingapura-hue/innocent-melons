package melons.innocent.maps.offroad;

/**
 * A way along a hillside: a strip that leans over to one side as steeply as it says for most of its length, and comes
 * to that from level ground, and goes back to it, over a stretch at either end. Behind its upper edge it falls one in
 * one.
 *
 * @param degrees how far it leans over
 * @param foot    how far across its lower edge is, in metres
 * @param rise    how much it rises over each metre across
 */
record SideSlope(int degrees, double foot, double rise) implements Piece {

    /** How wide it is, from where to where along it goes, and how long it takes to lean over, in metres. */
    static final double WIDE = 10;
    private static final double SOUTH = -170;
    private static final double NORTH = -60;
    private static final double EASES = 25;

    /** One that leans so far, its lower edge so far across. */
    SideSlope(final int degrees, final double foot) {
        this(degrees, foot, Math.tan(Math.toRadians(degrees)));
    }

    @Override
    public String called() {
        return "Side " + degrees + "°";
    }

    @Override
    public double high(final double across, final double along) {
        final double up = across - foot;
        final double in = Math.min(along - SOUTH, NORTH - along);
        if (up <= 0 || in <= 0) {
            return 0;
        }
        final double whole = up <= WIDE ? up * rise : Math.max(0, WIDE * rise - (up - WIDE));
        final double share = Math.min(1, in / EASES);
        return whole * share * share * (3 - 2 * share);
    }

    @Override
    public Plot plot() {
        return new Plot(foot, SOUTH, foot + WIDE, NORTH);
    }
}
