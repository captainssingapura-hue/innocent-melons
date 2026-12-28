package melons.innocent.frame.pickup.spec;

/**
 * How a rail is pressed and closed: two channels of sheet, their open sides toward each other, the outer one's top and
 * bottom over the inner one's, lapped and welded along. In centimetres.
 *
 * @param bend  how round a channel's corners are inside
 * @param lap   how far the outer channel's top and bottom lie over the inner's
 */
public record Pressed(double bend, double lap) {

    public Pressed {
        if (bend <= 0 || lap <= 0) {
            throw new IllegalArgumentException("sheet bent and lapped: " + bend + ", " + lap);
        }
    }

    /** How wide each channel's top and bottom are, from the back of its web, for a rail {@code wide} across. */
    public double flange(final double wide) {
        return (wide + lap) / 2;
    }
}
