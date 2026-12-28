package melons.innocent.earth.globe;

import java.util.Arrays;

/**
 * A tile's picture: each spot in the colour of its height, land and bed of the sea, with the light from the north-west.
 * Land in a hollow lower than the sea is land, and a lake is water, the darker the deeper its bed is known to be. Where
 * nothing is known of the heights it is one colour.
 *
 * @param relief how high the Earth is
 * @param tint   what colour is laid over it, but for its water
 * @param water  the lakes on it
 */
public record Painted(Relief relief, Tint tint, Water water) {

    /** Colours from the deepest up, each from its height in metres. */
    private static final int[][] RAMP = {{-9_000, 0x2f5f8a}, {-5_000, 0x4f82ac}, {-3_000, 0x6b9cc2}, {-1_000, 0x8db7d4},
            {-200, 0xb2d2e4}, {-1, 0xc9e2ee}, {0, 0x9dbf8e}, {200, 0xb5cd98}, {500, 0xd5d8a2}, {1_000, 0xdcc78e},
            {2_000, 0xc6a273}, {3_500, 0xa98468}, {5_000, 0xcfc4bd}, {6_500, 0xffffff}};
    private static final Hollows HOLLOWS = new Hollows();
    private static final int UNKNOWN = 0xffc6d6e0;
    private static final int OPAQUE = 0xff000000;
    /** A lake whose bed is not known is coloured as if it were so many metres deep. */
    private static final double DEEP = 400;
    private static final int SALT = 0xffe9e4d8;
    /** How much of a colour laid over the land there is in what is seen. */
    private static final double LAID = 0.42;
    /** How much a slope is lightened or darkened at the most. */
    private static final double SHADED = 0.45;
    /**
     * How steep a slope is that is most of the way to that, where a picture's dots are so many metres apart; nearer to,
     * slopes that were evened out are seen, and steeper ones are as usual.
     */
    private static final double STEEP = 0.075;
    private static final double APART = 20_000;
    private static final double STEEPER = 0.45;

    /** One with no colour laid over it, and no lakes. */
    public Painted(final Relief relief) {
        this(relief, (north, east) -> 0, (north, east, metres, apart) -> 0);
    }

    /** It {@code size} dots each way, by rows from the north-west, its outer dots on its edges, each as 0xAARRGGBB. */
    public int[] picture(final Tile tile, final int size) {
        final int[] picture = new int[size * size];
        if (!relief.known()) {
            Arrays.fill(picture, UNKNOWN);
            return picture;
        }
        final double apart = tile.degrees() / (size - 1);
        final int wide = size + 2;
        final double[] metres = new double[wide * wide];
        for (int row = 0; row < wide; row++) {
            final double north = Math.clamp(tile.north() - (row - 1) * apart, -90, 90);
            for (int column = 0; column < wide; column++) {
                metres[row * wide + column] = relief.metres(north, tile.west() + (column - 1) * apart, apart);
            }
        }
        final double dot = Math.toRadians(apart) * Spot.RADIUS_KM * 1_000;
        final double steep = STEEP * Math.pow(APART / dot, STEEPER);
        for (int row = 0; row < size; row++) {
            for (int column = 0; column < size; column++) {
                final int at = (row + 1) * wide + column + 1;
                final double slope = (metres[at + 1] - metres[at - 1] + metres[at + wide] - metres[at - wide]) / dot;
                final double north = tile.north() - row * apart;
                final double east = tile.west() + column * apart;
                picture[row * size + column] = lit(colour(north, east, metres[at], apart), slope / steep);
            }
        }
        return picture;
    }

    /** The colour of a spot so high, before there is light on it. */
    private int colour(final double north, final double east, final double metres, final double apart) {
        final double depth = water.depth(north, east, metres, apart);
        if (depth == Water.DRY) {
            return SALT;
        }
        return depth > 0 ? colour(-Math.max(DEEP, depth)) : over(colour(HOLLOWS.over(north, east, metres)), tint.colour(
                north, east));
    }

    /** The colour of a height. */
    int colour(final double metres) {
        int above = 1;
        while (above < RAMP.length - 1 && metres > RAMP[above][0]) {
            above++;
        }
        final double share = Math.clamp((metres - RAMP[above - 1][0]) / (RAMP[above][0] - RAMP[above - 1][0]), 0, 1);
        return mixed(RAMP[above - 1][1], RAMP[above][1], share);
    }

    private int over(final int colour, final int laid) {
        return laid == 0 ? colour : mixed(colour, laid, LAID);
    }

    /** So much of the way from one colour to another. */
    private int mixed(final int from, final int to, final double share) {
        int colour = OPAQUE;
        for (int shift = 0; shift <= 16; shift += 8) {
            final int one = from >> shift & 0xff;
            colour |= (int) Math.round(one + share * ((to >> shift & 0xff) - one)) << shift;
        }
        return colour;
    }

    private int lit(final int colour, final double towards) {
        // falling away to the north-west it faces the light
        final double light = 1 + SHADED * towards / Math.sqrt(1 + towards * towards);
        int made = OPAQUE;
        for (int shift = 0; shift <= 16; shift += 8) {
            made |= (int) Math.clamp(Math.round((colour >> shift & 0xff) * light), 0, 255) << shift;
        }
        return made;
    }
}
