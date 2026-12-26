package com.example.fxsuite.vulkan.device;

/**
 * What is drawn, counted as it is drawn and taken whole: a sum and a count to each draw, so that it may always be
 * kept. Of the card's thread alone, as everything of the card is.
 */
final class Counting {

    private static final int CORNERS = 3;

    private long triangles;
    private int draws;

    /** One draw more, of so many corners in each of so many copies. */
    void drawn(final int corners, final int copies) {
        triangles += (long) (corners / CORNERS) * copies;
        draws++;
    }

    /** All that was drawn since this was last taken, and the count begun again. */
    Counted taken() {
        final Counted counted = new Counted(triangles, draws);
        triangles = 0;
        draws = 0;
        return counted;
    }
}
