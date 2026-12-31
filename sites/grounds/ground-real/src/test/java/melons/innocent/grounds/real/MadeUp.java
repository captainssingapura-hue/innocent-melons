package melons.innocent.grounds.real;

import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.grounds.leaves.CropsKind;
import melons.innocent.grounds.leaves.Extent;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NaturalLand;
import melons.innocent.grounds.leaves.Numbers;
import melons.innocent.grounds.leaves.PlaceCharacter;
import melons.innocent.grounds.leaves.Points;
import melons.innocent.grounds.leaves.Rock;
import melons.innocent.grounds.leaves.WoodsKind;

/** A place of 2 km each way that is nowhere: gentle ground, woods in its west, and meadow, water and a village. */
record MadeUp() {

    /** How many points its ground has each way, and squares its cover, each some 9.3 m by 6.4 m. */
    static final int POINTS = 65;
    static final int WIDE = 400;
    static final int DEEP = 300;
    static final int WEST = 144_000 - WIDE / 2;
    static final int SOUTH = 552_000 - DEEP / 2;

    private float[] heights() {
        final float[] high = new float[POINTS * POINTS];
        for (int at = 0; at < high.length; at++) {
            high[at] = (float) (20_000 + 900 * Math.sin(at % POINTS * 0.3) + 700 * Math.cos(at / POINTS * 0.4));
        }
        return high;
    }

    private byte[] covers() {
        final byte[] written = new byte[WIDE * DEEP];
        for (int at = 0; at < written.length; at++) {
            final int column = at % WIDE;
            final int row = at / WIDE;
            final boolean pond = Math.hypot(column - 300, row - 150) < 6;
            final boolean village = Math.abs(column - 240) < 15 && Math.abs(row - 100) < 15;
            written[at] = (byte) (pond ? Cover.WATER : village ? Cover.BUILT : column < WIDE / 2 ? Cover.TREES
                    : Cover.GRASS).written();
        }
        return written;
    }

    /** Its ground, {@code more} centimetres higher at one point. */
    HeightGrid ground(final int point, final float more) {
        final float[] high = heights();
        high[point] += more;
        return new HeightGrid(new Points(-100_000, -100_000, 3_125, POINTS, POINTS), 1_000, new Figures(high));
    }

    /** What covers it, but for one square that is {@code as}. */
    CoverGrid cover(final int square, final Cover as) {
        final byte[] written = covers();
        written[square] = (byte) as.written();
        return new CoverGrid(WEST, SOUTH, WIDE, DEEP, new Numbers(written));
    }

    /** What is known of it. */
    LandLeaves leaves() {
        final NaturalLand land = new NaturalLand();
        return new LandLeaves(new Location(46, 12), new Extent("nowhere", 2_000, 2_000), new PlaceCharacter(9_999,
                9_999, 9_999, Rock.UNSAID, WoodsKind.UNSAID, CropsKind.UNSAID)).with(land.ground(), ground(0, 0)).with(
                        land.cover(), cover(0, Cover.TREES));
    }
}
