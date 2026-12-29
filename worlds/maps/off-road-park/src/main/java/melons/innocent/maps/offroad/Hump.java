package melons.innocent.maps.offroad;

/**
 * A hump right across the way, rounded, with no corner at its foot or on its top: so high, and as long whatever that
 * is, so that the higher it is the steeper it is come to.
 *
 * @param centimetres how high it is, in centimetres
 * @param middle      how far across its middle is, in metres
 * @param along       and how far along
 */
record Hump(int centimetres, double middle, double along) implements Piece {

    /** How wide it is, and how far each way along from its top it goes, in metres. */
    private static final double WIDE = 12.5;
    private static final double HALF = 2.5;

    @Override
    public String called() {
        return "Hump " + centimetres + " cm";
    }

    @Override
    public double high(final double x, final double z) {
        final double from = Math.abs(z - along);
        return Math.abs(x - middle) > WIDE / 2 || from >= HALF ? 0
                : centimetres / 100.0 * (1 + Math.cos(Math.PI * from / HALF)) / 2;
    }

    @Override
    public Plot plot() {
        return new Plot(middle - WIDE / 2, along - HALF, middle + WIDE / 2, along + HALF);
    }
}
