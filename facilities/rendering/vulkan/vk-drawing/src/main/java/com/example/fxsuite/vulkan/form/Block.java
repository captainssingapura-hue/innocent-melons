package com.example.fxsuite.vulkan.form;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * A box square to the frame it is in, from one corner to the one opposite, each of whose faces says where on the
 * surface its points are as that face lies: first how far along the face on the level, then how far up, then how far
 * into it. So a pattern laid across and up, as a wall's courses are, lies on every upright face as on a wall's front,
 * turned a quarter round on a side; and on a level face it lies as on something laid flat, along and across it. Where
 * a {@link Cuboid}'s points say only where they are, and a pattern is right on two of its faces alone.
 *
 * <p>Its points are where they are in the frame, not about the box's own middle, so the faces of boxes that lie in one
 * plane carry one pattern on from one to the next.
 */
public record Block(Vec3 least, Vec3 most) {

    public Block {
        if (!(most.x() > least.x() && most.y() > least.y() && most.z() > least.z())) {
            throw new IllegalArgumentException("a box has some size each way: " + least + " to " + most);
        }
    }

    /** Its six faces as triangles, two to a face. */
    public Mesh formed() {
        final Vec3 middle = least.plus(most).times(0.5);
        final Vec3 half = most.minus(least).times(0.5);
        final Forming forming = new Forming(middle);
        final List<Vec3> ways = List.of(new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1));
        final int[][] corners = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        for (int way = 0; way < ways.size(); way++) {
            final Vec3 one = ways.get((way + 1) % ways.size());
            final Vec3 other = ways.get((way + 2) % ways.size());
            for (final int side : new int[] {1, -1}) {
                final Vec3 out = ways.get(way).times(side);
                final int first = -1 + forming.point(corner(middle, half, out, one, other, corners[0]), out,
                        laid(way, corner(middle, half, out, one, other, corners[0])));
                for (int next = 1; next < corners.length; next++) {
                    final Vec3 where = corner(middle, half, out, one, other, corners[next]);
                    forming.point(where, out, laid(way, where));
                }
                forming.triangle(first + 1, first + 2, first + 3);
                forming.triangle(first + 1, first + 3, first + 4);
            }
        }
        return forming.formed();
    }

    private Vec3 corner(final Vec3 middle, final Vec3 half, final Vec3 out, final Vec3 one, final Vec3 other,
                        final int[] at) {
        final Vec3 unit = out.plus(one.times(at[0])).plus(other.times(at[1]));
        return middle.plus(new Vec3(unit.x() * half.x(), unit.y() * half.y(), unit.z() * half.z()));
    }

    /** Where on the surface the point at {@code where} is, on a face square to the {@code way}th way. */
    private Vec3 laid(final int way, final Vec3 where) {
        return way == 0 ? new Vec3(where.z(), where.y(), where.x())
                : way == 1 ? new Vec3(where.x(), where.z(), where.y()) : where;
    }
}
