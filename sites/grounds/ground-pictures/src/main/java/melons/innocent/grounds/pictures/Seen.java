package melons.innocent.grounds.pictures;

/** The ground as it is seen from above: its colour at any spot of it that some picture shows. */
public interface Seen {

    /** The ground's colour so far east and north, in metres, as 0xRRGGBB; less than nothing where it is not shown. */
    int colour(double east, double north);

    /** How bright the ground is there, of 255; less than nothing where it is not shown. */
    default double bright(final double east, final double north) {
        final int colour = colour(east, north);
        return colour < 0 ? -1 : 0.3 * (colour >> 16 & 255) + 0.59 * (colour >> 8 & 255) + 0.11 * (colour & 255);
    }
}
