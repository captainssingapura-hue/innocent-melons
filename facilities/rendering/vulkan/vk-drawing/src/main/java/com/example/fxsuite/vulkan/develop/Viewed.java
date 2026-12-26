package com.example.fxsuite.vulkan.develop;

/**
 * How bright the picture in view was, as its meter read it ({@link Metered}): the geometric mean of its light,
 * weighed toward the middle, and the light of its brightest part, each as so many doublings of a candela a square
 * metre; and the exposure value that makes of it, within bounds round what the light's own meter says.
 *
 * <p>The mean is brought to the film's middle grey, as the light's meter brings a grey card, and held back in dim
 * light by as much ({@link Exposure#held}), so a dark scene stays dark. Where the brightest part would then come
 * past {@link #TOP}, high on the film's shoulder but short of white, it is stopped down until it does not, so a lit
 * sign by night keeps its colour and its letters. Neither may take it more than {@link #LIGHTER} stops lighter than
 * the light's meter says, nor more than {@link #DARKER} stops darker: the light's meter knows day from night, and
 * the picture's only moves within that.
 */
public record Viewed(double mean, double top) {

    /** The film's middle grey, as exposed light: a grey card in the light metered comes to it. */
    private static final double KEY = 0.13;
    /** The most the brightest part may come to, as exposed light: some 250 of 255 on the screen. */
    private static final double TOP = 0.7;
    /** How much lighter and darker than the light's meter the picture's may take it, in stops. */
    private static final double LIGHTER = 2;
    private static final double DARKER = 10;
    /** The light that is the film's white, as a share of two to the exposure value. */
    private static final double WHITE = 1.2;

    /** Read back from the meter's one pixel, its four numbers as its looks left them. */
    public Viewed(final double[] pixel) {
        this(pixel[3] > 0 ? pixel[0] / pixel[3] : 0, pixel[1]);
    }

    /** The exposure value the picture's meter says, where the light's meter says {@code light}. */
    public double ev(final double light) {
        final double grey = new Exposure().held(mean - log(WHITE * KEY));
        final double brightest = top - log(WHITE * TOP);
        return Math.clamp(Math.max(grey, brightest), light - LIGHTER, light + DARKER);
    }

    private double log(final double number) {
        return Math.log(number) / Math.log(2);
    }
}
