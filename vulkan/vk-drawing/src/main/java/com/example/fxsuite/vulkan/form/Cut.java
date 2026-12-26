package com.example.fxsuite.vulkan.form;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * How a board was sawn from its log: where in the log its middle lay, and how it was turned about the grain. A place
 * in a log is said as wood is asked it: first how far along the log, then across it two ways, the pith near where
 * those two are nothing. Lengths are centimetres.
 *
 * @param along  how far along the log the board's middle lay
 * @param out    how far out from the pith
 * @param turned how far its face was turned from lying along the rings, in degrees: nothing, sawn along them
 *               (plain-sawn); a quarter turn, across them (quarter-sawn)
 */
public record Cut(double along, double out, double turned) {

    /**
     * Where in the log a point of the board is, the point being {@code length} along the board from its middle,
     * {@code width} across it and {@code thick} through it.
     */
    public Vec3 in(final double length, final double width, final double thick) {
        final double angle = Math.toRadians(turned);
        return new Vec3(along + length, out + thick * Math.cos(angle) - width * Math.sin(angle),
                thick * Math.sin(angle) + width * Math.cos(angle));
    }
}
