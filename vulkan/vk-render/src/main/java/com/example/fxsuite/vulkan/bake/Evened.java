package com.example.fxsuite.vulkan.bake;

/**
 * One picture of a bake being evened from a larger one, drawn part by part: each point of it the mean of {@code pixels}
 * by {@code pixels} of those drawn, of as many of them as the thing covers. What is drawn is solid where nothing was
 * and not where the thing is. Whole numbers are added, so it comes to the same however the parts come.
 */
final class Evened {

    private static final int PARTS = 3;
    private static final double BRIGHTEST = 255;

    private final int width;
    private final int pixels;
    private final int[] sums;
    private final int[] covered;

    /** Nothing yet, of a picture {@code width} points across and {@code height} down. */
    Evened(final int width, final int height, final int pixels) {
        this.width = width;
        this.pixels = pixels;
        this.sums = new int[PARTS * width * height];
        this.covered = new int[width * height];
    }

    /**
     * {@code drawn}, {@code wide} pixels to a row, added: the part of the picture whose first point is {@code left}
     * across and {@code top} down.
     */
    void taken(final int left, final int top, final int wide, final int[] drawn) {
        for (int y = 0; y < drawn.length / wide; y++) {
            final int row = (top + y / pixels) * width + left;
            for (int x = 0; x < wide; x++) {
                final int pixel = drawn[y * wide + x];
                if (pixel >>> 24 == 0) {
                    final int point = row + x / pixels;
                    covered[point]++;
                    sums[PARTS * point] += pixel >> 16 & 0xff;
                    sums[PARTS * point + 1] += pixel >> 8 & 0xff;
                    sums[PARTS * point + 2] += pixel & 0xff;
                }
            }
        }
    }

    /** How much of {@code point} the thing covers. */
    double cover(final int point) {
        return covered[point] / (double) (pixels * pixels);
    }

    /** The mean of the {@code part}th of its three numbers at {@code point}, from nothing to one. */
    double mean(final int point, final int part) {
        return covered[point] == 0 ? 0 : sums[PARTS * point + part] / (BRIGHTEST * covered[point]);
    }
}
