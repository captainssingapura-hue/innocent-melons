package melons.innocent.maps.offroad;

/**
 * Humps on the left and on the right in turn, as far from one to the next as a car's axles are apart or a little less:
 * so that it stands on two wheels at opposite corners, and its springs and its body are twisted one way and then the
 * other.
 *
 * @param centimetres how high they are, in centimetres
 * @param middle      how far across the middle of the way is, in metres
 * @param south       how far along it begins, in metres
 */
record Twist(int centimetres, double middle, double south) implements Piece {

    /** How wide and how long it is, how far it is from a hump to the next on its side, in metres. */
    private static final double WIDE = 12.5;
    private static final double LONG = 40;
    private static final double NEXT = 5;
    /** How far from its middle line a hump is whole, and how far it takes at either end to come to it. */
    private static final double WHOLE = 1.25;
    private static final double EASES = 5;

    @Override
    public String called() {
        return "Twist " + centimetres + " cm";
    }

    @Override
    public double high(final double x, final double z) {
        final double in = Math.min(z - south, south + LONG - z);
        if (Math.abs(x - middle) > WIDE / 2 || in <= 0) {
            return 0;
        }
        final double side = Math.clamp((x - middle) / WHOLE, -1, 1);
        final double hump = (1 + side * Math.cos(2 * Math.PI * (z - south) / NEXT)) / 2;
        return centimetres / 100.0 * hump * Math.min(1, in / EASES);
    }

    @Override
    public Plot plot() {
        return new Plot(middle - WIDE / 2, south, middle + WIDE / 2, south + LONG);
    }
}
