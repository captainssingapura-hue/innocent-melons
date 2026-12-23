package com.example.fxsuite.vulkan.bake;

/**
 * A picture's points where nothing was drawn given what lies nearest them: the picture is halved, each point the mean
 * of what there is of those it stands for, until every point has something, and then each empty point is given what
 * the point that stands for it in the smaller picture has. How solid a point is is left as it is. A way that is down to
 * a single point is halved no further.
 */
record Spread(int width, int height) {

    private static final int COLOURS = 0xffffff;

    /** {@code points} filled so, {@code full} saying of each whether it had anything; some do. */
    void over(final int[] points, final boolean[] full) {
        if (width == 1 && height == 1) {
            return;
        }
        final int across = Math.min(2, width);
        final int down = Math.min(2, height);
        final int half = width / across;
        final int[] smaller = new int[half * (height / down)];
        final boolean[] had = new boolean[smaller.length];
        boolean all = true;
        for (int point = 0; point < smaller.length; point++) {
            final int first = point / half * down * width + point % half * across;
            int many = 0;
            final int[] sums = new int[3];
            for (int each = 0; each < across * down; each++) {
                final int one = first + each / across * width + each % across;
                if (full[one]) {
                    many++;
                    sums[0] += points[one] >> 16 & 0xff;
                    sums[1] += points[one] >> 8 & 0xff;
                    sums[2] += points[one] & 0xff;
                }
            }
            all &= many == across * down;
            had[point] = many > 0;
            smaller[point] = many == 0 ? 0 : sums[0] / many << 16 | sums[1] / many << 8 | sums[2] / many;
        }
        if (all) {
            return;
        }
        new Spread(half, height / down).over(smaller, had);
        for (int point = 0; point < points.length; point++) {
            if (!full[point]) {
                points[point] = points[point] & ~COLOURS | smaller[point / width / down * half + point % width
                        / across];
            }
        }
    }
}
