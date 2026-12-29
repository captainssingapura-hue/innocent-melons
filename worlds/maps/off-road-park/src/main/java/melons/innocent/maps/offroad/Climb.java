package melons.innocent.maps.offroad;

/**
 * A way straight up and over: a bank as wide as a road, as steep going up as it says, level on top, and as steep down
 * again on the far side, so that it is climbed and come down either way. Its sides fall one in one to the field.
 *
 * @param degrees how steep it is
 * @param middle  how far across its middle is, in metres
 * @param rise    how much it rises over each metre along
 */
record Climb(int degrees, double middle, double rise) implements Piece {

    /** How high it is, how wide its way, how long its top, and how far along the middle of that is, in metres. */
    static final double TALL = 7.5;
    static final double WIDE = 12.5;
    private static final double TOP = 12.5;
    private static final double ALONG = 112.5;

    /** One so steep, its middle so far across. */
    Climb(final int degrees, final double middle) {
        this(degrees, middle, Math.tan(Math.toRadians(degrees)));
    }

    @Override
    public String called() {
        return degrees + "°";
    }

    @Override
    public double high(final double across, final double along) {
        final double beside = WIDE / 2 + TALL - Math.abs(across - middle);
        if (beside <= 0) {
            return 0;
        }
        final double before = Math.max(0, Math.abs(along - ALONG) - TOP / 2);
        return Math.max(0, Math.min(Math.min(TALL, beside), TALL - before * rise));
    }

    @Override
    public Plot plot() {
        final double half = TOP / 2 + TALL / rise;
        return new Plot(middle - WIDE / 2, ALONG - half, middle + WIDE / 2, ALONG + half);
    }
}
