package com.example.fxsuite.vulkan.form;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A board: a box lying any way, each of whose points says where in its log it is, as its {@link Cut} has it. So wood
 * asked at its points is one log's wood on all six faces, and agrees along every edge.
 *
 * @param middle where its middle is
 * @param length the whole of its length, as a way and a size: its grain runs along this
 * @param width  the whole of its width, square to that
 * @param thick  the whole of its thickness, square to both
 * @param cut    how it was sawn
 */
public record Board(Vec3 middle, Vec3 length, Vec3 width, Vec3 thick, Cut cut) {

    /** Its six faces, added to {@code forming}. */
    public void formed(final Forming forming) {
        final Vec3[] ways = {length, width, thick};
        final int[][] corners = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        for (int way = 0; way < ways.length; way++) {
            for (final int side : new int[] {1, -1}) {
                final double[] at = new double[3];
                at[way] = side;
                int first = 0;
                for (int corner = 0; corner < corners.length; corner++) {
                    at[(way + 1) % 3] = corners[corner][0];
                    at[(way + 2) % 3] = corners[corner][1];
                    final int point = forming.point(where(at), ways[way].unit().times(side), cut.in(
                            at[0] * length.length() / 2, at[1] * width.length() / 2, at[2] * thick.length() / 2));
                    first = corner == 0 ? point : first;
                }
                forming.faced(first, first + 1, first + 2);
                forming.faced(first, first + 2, first + 3);
            }
        }
    }

    /** By itself, as a mesh. */
    public Mesh formed() {
        final Forming forming = new Forming(middle);
        formed(forming);
        return forming.formed();
    }

    private Vec3 where(final double[] at) {
        return middle.plus(length.times(at[0] / 2)).plus(width.times(at[1] / 2)).plus(thick.times(at[2] / 2));
    }
}
