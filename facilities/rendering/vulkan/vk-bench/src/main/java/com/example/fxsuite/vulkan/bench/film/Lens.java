package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.view.Camera;

/**
 * The lens a film is taken through, as those who take films say it: of a camera whose picture is thirty-six
 * millimetres wide behind it, whatever its shape.
 *
 * @param millimetres its focal length: the longer, the less it sees, and the nearer together all it sees is
 * @param stop        its opening, as so many times less wide than it is long: nothing, and all is in focus
 */
public record Lens(double millimetres, double stop) {

    /** How wide the picture behind it is, in millimetres. */
    private static final double WIDE = 36;
    /** The one that sees as the game does from outside: forty-eight degrees, bottom to top of a picture 16 by 9. */
    private static final double USUAL = WIDE * 9 / 16 / 2 / Math.tan(Math.toRadians(24));
    private static final double CENTIMETRE = 10;

    public Lens {
        if (!(millimetres > 0 && stop >= 0)) {
            throw new IllegalArgumentException("a lens is some millimetres long, and open: " + millimetres + ", "
                    + stop);
        }
    }

    /** One that sees as the game does from outside, all in focus. */
    public Lens() {
        this(USUAL, 0);
    }

    /** The one {@code camera} sees through where its picture is {@code shape} times as wide as high. */
    public Lens(final Camera camera, final double shape, final double stop) {
        this(WIDE / shape / 2 / Math.tan(Math.toRadians(camera.fieldOfView()) / 2), stop);
    }

    /** How many degrees it sees from bottom to top of a picture {@code shape} times as wide as high. */
    public double field(final double shape) {
        return 2 * Math.toDegrees(Math.atan(WIDE / shape / 2 / millimetres));
    }

    /** From how far off a picture is {@code across} wide where what it is of is. */
    double off(final double across) {
        return across * millimetres / WIDE;
    }

    /** How many times further off than with the usual one what is seen is as wide in the picture. */
    public double further() {
        return millimetres / USUAL;
    }

    /** How wide it is open, in centimetres. */
    double opening() {
        return stop > 0 ? millimetres / stop / CENTIMETRE : 0;
    }
}
