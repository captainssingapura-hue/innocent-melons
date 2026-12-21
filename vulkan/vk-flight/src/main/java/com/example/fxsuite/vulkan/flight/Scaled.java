package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * A figure drawn so much of its full size, about its feet.
 *
 * @param scale how big, of its full size
 */
record Scaled(double scale) {

    /** {@code parts} made as big as the figure is, about {@code feet}, which stay where they are. */
    List<Courier.Placed> about(final List<Courier.Placed> parts, final Vec3 feet) {
        if (scale == 1) {
            return parts;
        }
        final Mat4 about = new Mat4(feet).times(new Sized(scale).matrix()).times(new Mat4(feet.times(-1)));
        return parts.stream().map(part -> new Courier.Placed(part.tone(), about.times(part.stands()), part.round(),
                part.tint())).toList();
    }
}
