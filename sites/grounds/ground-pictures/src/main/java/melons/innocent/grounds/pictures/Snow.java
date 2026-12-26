package melons.innocent.grounds.pictures;

/**
 * Which points of a picture are taken as snow: those pale enough and with next to no colour of their own.
 *
 * @param pale how light the darkest of a point's red, green and blue is at least, of 255
 * @param grey how far its lightest and its darkest of them are apart at most
 */
public record Snow(int pale, int grey) {

    /** What suits a picture taken on a clear day: no darker than 150, no more than 45 apart. */
    public Snow() {
        this(150, 45);
    }

    /** Each point of {@code picture}, whether it is snow. */
    public boolean[] lying(final Picture picture) {
        final boolean[] lying = new boolean[picture.colour().length];
        for (int at = 0; at < lying.length; at++) {
            lying[at] = is(picture.colour()[at]);
        }
        return lying;
    }

    /** Whether a colour is snow's. */
    public boolean is(final int colour) {
        final int red = colour >> 16 & 255;
        final int green = colour >> 8 & 255;
        final int blue = colour & 255;
        final int least = Math.min(red, Math.min(green, blue));
        return least > pale && Math.max(red, Math.max(green, blue)) - least < grey;
    }
}
