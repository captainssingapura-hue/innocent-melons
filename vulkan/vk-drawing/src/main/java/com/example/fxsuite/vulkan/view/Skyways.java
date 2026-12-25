package com.example.fxsuite.vulkan.view;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * Every way there is from level to straight up, laid out on a square, and so many of them picked out evenly on a grid
 * over it: what a thing that is never seen from below is pictured from, {@code across} ways along each side. The upper
 * half of an octahedron, pressed flat, is a square standing on its corner; turned by an eighth, it fills the square:
 * straight up is the middle, and every level way is on the rim, which goes once round. Neighbouring places on the
 * square are neighbouring ways, and no part of the sky has many more of them than another.
 *
 * <p>Things are looked at from low down far more than from over them, and near level a thing changes the most as the
 * eye goes up: so ways may be taken as so many times as high as they are before they are laid out ({@code low}). Of
 * one, they are laid out as they are; of more, the more of the grid is near level.
 *
 * <p>A way between those of the grid lies in one of the grid's triangles, each of its squares being cut in two; the
 * three ways at the triangle's corners stand for it, each by a share ({@link #near}): all of one, where it is that way
 * itself, and going over evenly from any to any other. A way under level is taken as the level one below which it is.
 *
 * <p>Each way of the grid is looked back along with a right and an up of its own ({@link #turned}): level to the right
 * of whoever looks, and up as nearly as it can be.
 */
public record Skyways(int across, double low) {

    /** Straight up has no right of its own: every way is taken to lean by so little along the world's right. */
    public static final double LEANS = 1e-5;

    /** One of the grid's ways, its column and row, and how much it stands for a way near it. */
    public record Near(int column, int row, double share) {
    }

    public Skyways {
        if (!(low > 0)) {
            throw new IllegalArgumentException("ways are taken some times as high as they are, not " + low);
        }
        if (across < 2) {
            throw new IllegalArgumentException("a grid of ways is two or more along each side, not " + across);
        }
    }

    /** The way in {@code column} and {@code row} of the grid, one long: from the thing toward whoever looks. */
    public Vec3 way(final int column, final int row) {
        final double one = 2.0 * column / (across - 1) - 1;
        final double other = 2.0 * row / (across - 1) - 1;
        final double x = (one + other) / 2 + LEANS;
        final double z = (one - other) / 2;
        return new Vec3(x, Math.max(0, 1 - Math.abs(x) - Math.abs(z)) / low, z).unit();
    }

    /** Where {@code way} falls on the square: how far along each side, from nothing to one. */
    public double[] placed(final Vec3 way) {
        final double up = Math.max(0, way.y()) * low;
        final double by = 1 / (Math.abs(way.x()) + up + Math.abs(way.z()));
        return new double[] {((way.x() + way.z()) * by + 1) / 2, ((way.x() - way.z()) * by + 1) / 2};
    }

    /** The three of the grid's ways that {@code way} lies among, whose shares are one together. */
    public List<Near> near(final Vec3 way) {
        final double[] placed = placed(way);
        final double column = Math.clamp(placed[0], 0, 1) * (across - 1);
        final double row = Math.clamp(placed[1], 0, 1) * (across - 1);
        final int left = Math.min((int) column, across - 2);
        final int top = Math.min((int) row, across - 2);
        final double over = column - left;
        final double down = row - top;
        final boolean wide = over >= down;
        return List.of(new Near(left, top, 1 - Math.max(over, down)),
                new Near(left + (wide ? 1 : 0), top + (wide ? 0 : 1), Math.abs(over - down)),
                new Near(left + 1, top + 1, Math.min(over, down)));
    }

    /**
     * What turns a thing so that the grid's way in {@code column} and {@code row} looks at whoever looks along the
     * world's ahead: its right to the world's right, its up to the world's up, and the way itself back at them.
     */
    public Mat4 turned(final int column, final int row) {
        final Vec3 out = way(column, row);
        final Vec3 right = out.cross(new Vec3(0, 1, 0)).unit();
        return new Mat4(right, right.cross(out), out.times(-1));
    }
}
