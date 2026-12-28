package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.space.Vec3;

/** What knows of a picture what in it is behind something else: said to a {@link Pass} by whoever draws what hides. */
@FunctionalInterface
public interface Behind {

    /** Whether nothing in the box from {@code least} to {@code most}, in the world, can be seen in the picture. */
    boolean hides(Vec3 least, Vec3 most);
}
