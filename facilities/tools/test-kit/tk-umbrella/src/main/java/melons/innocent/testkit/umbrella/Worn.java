package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;

/**
 * Some of what an object is drawn as: all of it that is of one surface.
 *
 * @param surface what it is drawn in
 * @param tint    the colour it is told, where its surface takes its colour from the thing
 * @param mesh    its mesh, in the frame of the thing or the part it goes with
 */
public record Worn(Surface surface, Vec3 tint, Mesh mesh) {
}
