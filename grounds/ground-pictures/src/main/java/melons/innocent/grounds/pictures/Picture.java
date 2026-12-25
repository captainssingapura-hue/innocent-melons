package melons.innocent.grounds.pictures;

/**
 * A picture taken from above: its points' colours, a row after another from its top, each as 0xAARRGGBB.
 *
 * @param wide   how many points across
 * @param high   how many down
 * @param colour each point's colour
 */
public record Picture(int wide, int high, int[] colour) {

    public Picture {
        if (wide <= 0 || high <= 0 || colour.length != wide * high) {
            throw new IllegalArgumentException("a picture has a colour to each of its points: " + wide + " by "
                    + high);
        }
    }

    /** Whether the point is within it. */
    public boolean has(final int across, final int down) {
        return across >= 0 && down >= 0 && across < wide && down < high;
    }
}
