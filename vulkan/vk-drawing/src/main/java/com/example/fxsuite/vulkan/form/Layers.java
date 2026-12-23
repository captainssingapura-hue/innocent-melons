package com.example.fxsuite.vulkan.form;

import java.nio.IntBuffer;
import java.util.List;

/**
 * A picture for a thing to wear, as Java has it: of one layer or several, one to each thing it says (a colour, a way, a
 * number), all of them so many points across and so many down, a point a colour as a screen takes it, solid, then red,
 * green and blue, a byte each, row by row from the top. The very points the card is handed to keep it
 * ({@code Card.print}), so what Java reads of a place is what the card reads there.
 *
 * <p>A place between points is the four nearest it, blended, and past a picture's edge its edge goes on. A picture
 * is always read here as finely as it was made: the card, where a pixel covers several of a picture's points, reads
 * one of the halved sizes it keeps of it instead, and there the two do not agree.
 */
public final class Layers {

    private static final double BRIGHTEST = 255;
    private static final int BYTE = 0xff;
    /** Red, green, blue, and how solid. */
    private static final int PARTS = 4;

    private final int width;
    private final int height;
    private final List<int[]> each;

    /** A picture {@code size} points across and as many down, the first of {@code each} its lowest layer. */
    public Layers(final int size, final List<int[]> each) {
        this(size, size, each);
    }

    /** One {@code width} points across and {@code height} down, the first of {@code each} its lowest layer. */
    public Layers(final int width, final int height, final List<int[]> each) {
        if (each.isEmpty() || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("a picture has a layer or more, each some points wide and tall: "
                    + each.size() + " of " + width + " by " + height);
        }
        for (final int[] layer : each) {
            if (layer.length != width * height) {
                throw new IllegalArgumentException(layer.length + " points do not make a layer " + width + " by "
                        + height);
            }
        }
        this.width = width;
        this.height = height;
        this.each = each.stream().map(int[]::clone).toList();
    }

    /** How many points across it is. */
    public int width() {
        return width;
    }

    /** How many points down. */
    public int height() {
        return height;
    }

    /** How many layers it has. */
    public int count() {
        return each.size();
    }

    /** The points of layer {@code layer}, counted from nothing, row by row from the top; to be read and not changed. */
    public IntBuffer points(final int layer) {
        return IntBuffer.wrap(each.get(layer)).asReadOnlyBuffer();
    }

    /**
     * What layer {@code layer} has at the place {@code across} it and {@code down} it, each from nothing at one edge
     * to one at the other: red, green, blue and how solid, each from nothing to one. A layer past the last is the
     * last, as the card has it, and one before the first the first.
     */
    public double[] at(final double layer, final double across, final double down) {
        final int[] picture = each.get((int) Math.clamp(Math.floor(layer + 0.5), 0, each.size() - 1));
        final double x = across * width - 0.5;
        final double y = down * height - 0.5;
        final int left = (int) Math.floor(x);
        final int top = (int) Math.floor(y);
        final double right = x - left;
        final double under = y - top;
        final double[] read = new double[PARTS];
        for (int part = 0; part < PARTS; part++) {
            final double upper = part(picture, left, top, part) * (1 - right)
                    + part(picture, left + 1, top, part) * right;
            final double lower = part(picture, left, top + 1, part) * (1 - right)
                    + part(picture, left + 1, top + 1, part) * right;
            read[part] = (upper * (1 - under) + lower * under) / BRIGHTEST;
        }
        return read;
    }

    /** One of a point's four bytes, red first and how solid last; a point past an edge is the edge's. */
    private int part(final int[] picture, final int x, final int y, final int which) {
        final int point = picture[Math.clamp(y, 0, height - 1) * width + Math.clamp(x, 0, width - 1)];
        return point >> 8 * ((PARTS + 2 - which) % PARTS) & BYTE;
    }
}
