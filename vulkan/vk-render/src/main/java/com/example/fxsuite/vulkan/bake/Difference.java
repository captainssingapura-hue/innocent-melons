package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.worked.Picture;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Two pictures of one view, of a thing as it is and of what stands in for it: how far apart they are wherever either
 * shows anything but the sky, how much lighter or darker the second is, and where. No card is asked.
 *
 * @param real  the thing as it is
 * @param other what stands in for it, in a picture as large
 * @param sky   the colour, as a screen takes it, where there is nothing of either
 */
public record Difference(Picture real, Picture other, int sky) {

    private static final int PARTS = 3;
    private static final int FULL = 255;
    /** How many pixels each way are evened together, for what the eye takes in at once. */
    private static final int BLOCK = 8;
    /** How far from the sky's colour a pixel still is sky: the glow round what is bright reaches so far into it. */
    private static final int NEARLY = 2;
    /** How many times a pixel's difference is shown, so that a small one is seen. */
    private static final int SHOWN = 4;
    private static final int SOLID = 0xff000000;
    private static final int GREY = 0x181818;

    public Difference {
        if (real.width() != other.width() || real.height() != other.height()) {
            throw new IllegalArgumentException("two pictures of one view are as large as each other: " + real.width()
                    + " by " + real.height() + ", " + other.width() + " by " + other.height());
        }
    }

    /**
     * How far apart the two are, over the pixels that are not sky in both; each figure out of 255.
     *
     * @param looked   how many pixels that is
     * @param changed  how many of them are not the very same in both
     * @param most     how far apart the furthest apart of them are, in the one of their three colours that is most so
     * @param mean     how far apart they are on the mean, reckoned the same
     * @param evened   the same once each eight by eight of them are evened together: grain gone, what is wrong over an
     *                 area left
     * @param brighter how much lighter the second is on the mean, darker where less than nothing
     * @param bright   how light the first is
     */
    public record Apart(int looked, int changed, int most, double mean, double evened, double brighter,
                        double bright) {

        /** How much lighter the second is, of a hundred parts of how light the first is. */
        public double percent() {
            return bright > 0 ? 100 * brighter / bright : 0;
        }

        /** It, in a line. */
        public String said() {
            return looked == 0 ? "nothing but sky in either" : String.format(Locale.ENGLISH, "%.1f of 255 apart on the"
                    + " mean, %.1f evened over 8 by 8, %d at the most, over %,d pixels; %+.1f lighter than %.1f"
                    + " (%+.0f%%)", mean, evened, most, looked, brighter, bright, percent());
        }
    }

    /** How far apart the two are. */
    public Apart apart() {
        final Sum sum = new Sum();
        for (int down = 0; down < real.height(); down += BLOCK) {
            for (int across = 0; across < real.width(); across += BLOCK) {
                block(sum, across, down);
            }
        }
        final double each = Math.max(1, sum.looked);
        return new Apart(sum.looked, sum.changed, sum.most, sum.apart / each, sum.evened / each, sum.lighter / each
                / PARTS, sum.bright / each / PARTS);
    }

    /** How many pixels are more than {@code much} of 255 apart, in the one of their three colours that is most so. */
    public int over(final int much) {
        int all = 0;
        for (int at = 0; at < real.width() * real.height(); at++) {
            all += most(at % real.width(), at / real.width()) > much ? 1 : 0;
        }
        return all;
    }

    /** What is added up over the pixels, in whole parts of 255. */
    private static final class Sum {
        private int looked;
        private int changed;
        private int most;
        private long apart;
        private long evened;
        private long lighter;
        private long bright;
    }

    private void block(final Sum sum, final int across, final int down) {
        final int[] less = new int[PARTS];
        for (int y = down; y < Math.min(down + BLOCK, real.height()); y++) {
            for (int x = across; x < Math.min(across + BLOCK, real.width()); x++) {
                if (!open(x, y)) {
                    for (int part = 0; part < PARTS; part++) {
                        final int apart = other.part(x, y, part) - real.part(x, y, part);
                        less[part] += apart;
                        sum.lighter += apart;
                        sum.bright += real.part(x, y, part);
                    }
                    final int most = most(x, y);
                    sum.looked++;
                    sum.changed += most > 0 ? 1 : 0;
                    sum.most = Math.max(sum.most, most);
                    sum.apart += most;
                }
            }
        }
        sum.evened += Arrays.stream(less).map(Math::abs).max().orElseThrow();
    }

    /** How far apart the two are at a pixel, in the one of its three colours that is most so. */
    private int most(final int x, final int y) {
        int most = 0;
        for (int part = 0; part < PARTS; part++) {
            most = Math.max(most, Math.abs(other.part(x, y, part) - real.part(x, y, part)));
        }
        return most;
    }

    /** Whether a pixel is sky in both. */
    private boolean open(final int x, final int y) {
        return open(real, x, y) && open(other, x, y);
    }

    private boolean open(final Picture of, final int x, final int y) {
        for (int part = 0; part < PARTS; part++) {
            if (Math.abs(of.part(x, y, part) - (sky >> Byte.SIZE * (PARTS - 1 - part) & FULL)) > NEARLY) {
                return false;
            }
        }
        return true;
    }

    /**
     * Where the two differ, as a picture as large: black where they do not, and grey where both are sky; orange where
     * the second is lighter and blue where it is darker, four times as strong as it is.
     */
    public Picture shown() {
        final int[] pixels = new int[real.width() * real.height()];
        for (int at = 0; at < pixels.length; at++) {
            pixels[at] = SOLID | shown(at % real.width(), at / real.width());
        }
        return new Picture(real.width(), pixels);
    }

    private int shown(final int x, final int y) {
        if (open(x, y)) {
            return GREY;
        }
        final int strong = Math.min(FULL, SHOWN * most(x, y));
        int lighter = 0;
        for (int part = 0; part < PARTS; part++) {
            lighter += other.part(x, y, part) - real.part(x, y, part);
        }
        final int half = strong / 2;
        return lighter >= 0 ? strong << 16 | half << 8 : half << 8 | strong;
    }

    /** The first, the second and where they differ in one picture, beside each other with a black line between. */
    public Picture row() {
        final List<Picture> all = List.of(real, other, shown());
        final int gap = 4;
        final int wide = PARTS * real.width() + 2 * gap;
        final int[] pixels = new int[wide * real.height()];
        Arrays.fill(pixels, SOLID);
        for (int y = 0; y < real.height(); y++) {
            for (int which = 0; which < PARTS; which++) {
                for (int x = 0; x < real.width(); x++) {
                    pixels[y * wide + which * (real.width() + gap) + x] = all.get(which).at(x, y);
                }
            }
        }
        return new Picture(wide, pixels);
    }
}
