package com.example.fxsuite.vulkan.bake;

/**
 * A picture's points where nothing was drawn given what lies nearest them: the picture is halved, each point the mean
 * of what there is of the four it stands for, until every point has something, and then each empty point is given what
 * the point that stands for it in the smaller picture has. How solid a point is is left as it is.
 */
record Spread(int size) {

    private static final int COLOURS = 0xffffff;

    /** {@code points} filled so, {@code full} saying of each whether it had anything; some do. */
    void over(final int[] points, final boolean[] full) {
        if (size == 1) {
            return;
        }
        final int half = size / 2;
        final int[] smaller = new int[half * half];
        final boolean[] had = new boolean[half * half];
        boolean all = true;
        for (int point = 0; point < smaller.length; point++) {
            final int first = point / half * 2 * size + point % half * 2;
            final int[] four = {first, first + 1, first + size, first + size + 1};
            int many = 0;
            final int[] sums = new int[3];
            for (final int one : four) {
                if (full[one]) {
                    many++;
                    sums[0] += points[one] >> 16 & 0xff;
                    sums[1] += points[one] >> 8 & 0xff;
                    sums[2] += points[one] & 0xff;
                }
            }
            all &= many == four.length;
            had[point] = many > 0;
            smaller[point] = many == 0 ? 0 : sums[0] / many << 16 | sums[1] / many << 8 | sums[2] / many;
        }
        if (all) {
            return;
        }
        new Spread(half).over(smaller, had);
        for (int point = 0; point < points.length; point++) {
            if (!full[point]) {
                points[point] = points[point] & ~COLOURS | smaller[point / size / 2 * half + point % size / 2];
            }
        }
    }
}
