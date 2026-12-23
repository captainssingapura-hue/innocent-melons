package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;

import java.util.List;

/**
 * One piece of a thing that is baked, as it is at its finest; or many alike, a tree of a wood, say.
 *
 * @param surface what it is of
 * @param tint    the colour it is told, for a surface that takes one; else white
 * @param mesh    its form, in its own frame
 * @param stands  where it stands among the rest
 * @param shown   whether it is in the pictures; if not, it only stands beside what is, and hides sky from it
 * @param copies  where each copy of it is before it stands so: none said, it is there once, as it is
 */
public record Stood(Surface surface, Vec3 tint, Mesh mesh, Mat4 stands, boolean shown, List<Mat4> copies) {

    public Stood {
        copies = List.copyOf(copies);
    }

    /** One piece, and no copy of it. */
    public Stood(final Surface surface, final Vec3 tint, final Mesh mesh, final Mat4 stands, final boolean shown) {
        this(surface, tint, mesh, stands, shown, List.of());
    }
}
