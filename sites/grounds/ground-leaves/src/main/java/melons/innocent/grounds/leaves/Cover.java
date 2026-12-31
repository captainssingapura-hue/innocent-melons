package melons.innocent.grounds.leaves;

/**
 * What covers a spot of the Earth, as the land-cover map classes it: the eleven kinds of ESA WorldCover, each with the
 * number the map writes for it, and none where the map says nothing.
 */
public enum Cover {

    NONE(0, "nothing said"),
    TREES(10, "tree cover"),
    SHRUB(20, "shrubland"),
    GRASS(30, "grassland"),
    CROPS(40, "cropland"),
    BUILT(50, "built-up"),
    BARE(60, "bare or sparse vegetation"),
    SNOW(70, "snow and ice"),
    WATER(80, "permanent water"),
    WETLAND(90, "herbaceous wetland"),
    MANGROVE(95, "mangroves"),
    MOSS(100, "moss and lichen");

    private final int written;
    private final String called;

    Cover(final int written, final String called) {
        this.written = written;
        this.called = called;
    }

    /** The number the map writes for it. */
    public int written() {
        return written;
    }

    /** What the map calls it. */
    public String called() {
        return called;
    }

    /** The kind the map writes {@code number} for: none, where it is no kind's. */
    public Cover of(final int number) {
        for (final Cover cover : values()) {
            if (cover.written == number) {
                return cover;
            }
        }
        return NONE;
    }
}
