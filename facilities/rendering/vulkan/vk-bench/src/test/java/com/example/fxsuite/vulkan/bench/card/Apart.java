package com.example.fxsuite.vulkan.bench.card;

import com.example.fxsuite.vulkan.worked.Picture;

import java.util.Locale;

/**
 * How far apart two pictures of one thing are, of 255, wherever both have it well within its edges: of how many pixels,
 * the most any is apart, the mean of them, how many are more than two and more than ten apart; and how much brighter
 * the first is than the second on the whole.
 */
record Apart(int looked, int most, double mean, int overTwo, int overTen, double brighter) {

    /** {@code one} against {@code other}, what is of the colour {@code sky} in either left out, and all beside it. */
    Apart(final Picture one, final Picture other, final int sky) {
        this(new Counting(one, other, sky).counted());
    }

    private Apart(final double[] counted) {
        this((int) counted[0], (int) counted[1], counted[2] / counted[0], (int) counted[3], (int) counted[4],
                counted[5] / counted[0]);
    }

    String said() {
        return String.format(Locale.ROOT, "%d of 255 at the most, %.2f on the mean, %+.2f brighter; of %d pixels %.1f%%"
                + " over 2, %.1f%% over 10", most, mean, brighter, looked, 100.0 * overTwo / looked, 100.0 * overTen
                / looked);
    }

    private record Counting(Picture one, Picture other, int sky) {

        private static final int WITHIN = 3;

        private double[] counted() {
            final double[] all = new double[6];
            for (int y = WITHIN; y < one.height() - WITHIN; y++) {
                for (int x = WITHIN; x < one.width() - WITHIN; x++) {
                    if (counts(x, y)) {
                        int most = 0;
                        for (int part = 0; part < 3; part++) {
                            final int less = one.part(x, y, part) - other.part(x, y, part);
                            most = Math.max(most, Math.abs(less));
                            all[5] += less / 3.0;
                        }
                        all[0]++;
                        all[1] = Math.max(all[1], most);
                        all[2] += most;
                        all[3] += most > 2 ? 1 : 0;
                        all[4] += most > 10 ? 1 : 0;
                    }
                }
            }
            return all;
        }

        private boolean counts(final int x, final int y) {
            for (int down = -WITHIN; down <= WITHIN; down += WITHIN) {
                for (int across = -WITHIN; across <= WITHIN; across += WITHIN) {
                    if ((one.at(x + across, y + down) & 0xffffff) == sky || (other.at(x + across, y + down) & 0xffffff)
                            == sky) {
                        return false;
                    }
                }
            }
            return true;
        }
    }
}
