package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;

/**
 * One piece of a thing that is baked, as it is at its finest.
 *
 * @param surface what it is of
 * @param tint    the colour it is told, for a surface that takes one; else white
 * @param mesh    its form, in its own frame
 * @param stands  where it stands among the rest
 * @param shown   whether it is in the pictures; if not, it only stands beside what is, and hides sky from it
 */
public record Stood(Surface surface, Vec3 tint, Mesh mesh, Mat4 stands, boolean shown) {
}
