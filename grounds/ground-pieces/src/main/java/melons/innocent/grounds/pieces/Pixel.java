package melons.innocent.grounds.pieces;

/**
 * One pixel of a picture as an angle, for whoever reckons how large a thing is on it: a picture that sees {@code view}
 * degrees from top to bottom in {@code tall} pixels.
 */
public record Pixel(double view, double tall) {

    /** One of a game's window: what the walks see, as tall as a large screen lets it be. */
    public Pixel() {
        this(48, 2_080);
    }

    public Pixel {
        if (!(view > 0 && view < 180) || !(tall > 0)) {
            throw new IllegalArgumentException("a picture sees some way in some pixels: " + view + " degrees, " + tall);
        }
    }

    /** How wide it is, in so much across for each one off: 2 tan(view / 2) / the picture's height in pixels. */
    public double angle() {
        return 2 * Math.tan(Math.toRadians(view) / 2) / tall;
    }

    /**
     * What a picture {@code pixels} tall sees from top to bottom, in degrees, for its pixels to be as large as this; or
     * {@code times} smaller, so that all in it is as many times as large.
     */
    public double field(final double pixels, final double times) {
        return Math.toDegrees(2 * Math.atan(pixels * angle() / 2 / times));
    }
}
