package com.example.fxsuite.vulkan.view;

/**
 * The size a thing has on the screen in a game's window, for a picture that is not that window: how many degrees a
 * picture so many pixels tall is to see from top to bottom for what is in it to be as large, pixel for pixel, as in a
 * window {@code window} pixels tall that sees {@code field} degrees; or so many times as large.
 *
 * @param window how many pixels tall the game's window is
 * @param field  how many degrees it sees from top to bottom
 */
public record TrueSize(double window, double field) {

    /** A window as tall as a large screen lets one be, seeing what the walks see. */
    public TrueSize() {
        this(2_080, 48);
    }

    public TrueSize {
        if (!(window > 0) || !(field > 0 && field < 180)) {
            throw new IllegalArgumentException("a window some pixels tall that sees some way: " + window + ", "
                    + field);
        }
    }

    /** How many pixels across a thing is for each time its distance goes into its size. */
    private double deep() {
        return window / 2 / Math.tan(Math.toRadians(field) / 2);
    }

    /** What a picture {@code pixels} tall sees from top to bottom, in degrees, {@code times} as large as true. */
    public double field(final int pixels, final double times) {
        return Math.toDegrees(2 * Math.atan(pixels / 2.0 / (deep() * times)));
    }

    /** How many pixels across a thing so large is, square on and so far off, in any one unit. */
    public double pixels(final double large, final double far) {
        return deep() * large / far;
    }
}
