package melons.innocent.maps.land;

import melons.innocent.grounds.core.Ground;

import java.util.stream.IntStream;

/**
 * A land as painted on a map: in the colour of what covers it, lit from the north-west as maps are, with its contours;
 * each of the three if it is asked for.
 *
 * @param covered whether in the colours of what covers it, and not all in one
 * @param lit     whether lit
 * @param lined   whether with its contours
 */
record Painted(boolean covered, boolean lit, boolean lined) {

    private static final int PAPER = 0xfff4f2ec;
    private static final int PLAIN = 0xffefe9da;
    private static final int LINE = 0xff7d4f24;
    private static final int WHITE = 0xffffffff;
    private static final int BLACK = 0xff1c2430;
    /** How bright level land is: what is brighter is whitened, what is darker darkened. */
    private static final double LEVEL = Math.sqrt(0.5);
    private static final double WHITENED = 0.9;
    private static final double DARKENED = 0.78;
    private static final double INKED = 0.8;

    /** {@code seen}'s pixels, row after row from the top, with {@code contours} and {@code fine} pixels to a point. */
    int[] of(final Seen seen, final Contours contours, final double fine) {
        final int[] pixels = new int[seen.wide() * seen.tall()];
        IntStream.range(0, seen.tall()).parallel().forEach(down -> {
            for (int across = 0; across < seen.wide(); across++) {
                pixels[down * seen.wide() + across] = seen.on(across, down) ? pixel(seen, across, down, contours, fine)
                        : PAPER;
            }
        });
        return pixels;
    }

    private int pixel(final Seen seen, final int across, final int down, final Contours contours, final double fine) {
        final double east = seen.eastward(across, down);
        final double north = seen.northward(across, down);
        int colour = covered ? colour(seen.cover(across, down)) : PLAIN;
        if (lit) {
            final double bright = (0.5 * east - 0.5 * north + LEVEL) / Math.sqrt(1 + east * east + north * north);
            colour = bright > LEVEL ? mixed(colour, WHITE, WHITENED * (bright - LEVEL))
                    : mixed(colour, BLACK, DARKENED * (LEVEL - Math.max(0, bright)) / LEVEL);
        }
        return lined ? mixed(colour, LINE, INKED * contours.dark(seen.metres(across, down), Math.hypot(east, north)
                * seen.pixel(), fine)) : colour;
    }

    /** What colour a kind of ground has on a map. */
    int colour(final Ground ground) {
        return switch (ground) {
            case FOREST -> 0xffb7cda0;
            case GRASS -> 0xffe2e3ad;
            case SCREE, DOLOMITE_SCREE -> 0xffddd2bf;
            case ROCK, DOLOMITE -> 0xffc9beb4;
            case SNOW -> 0xfff7fafd;
            default -> PLAIN;
        };
    }

    /** One colour with so much of another mixed into it. */
    private int mixed(final int one, final int other, final double much) {
        int made = 0xff;
        for (int shift = 16; shift >= 0; shift -= 8) {
            final int from = one >> shift & 0xff;
            made = made << 8 | (int) Math.round(from + ((other >> shift & 0xff) - from) * much);
        }
        return made;
    }
}
