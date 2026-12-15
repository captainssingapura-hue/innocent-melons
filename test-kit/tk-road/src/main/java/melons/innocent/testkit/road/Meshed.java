package melons.innocent.testkit.road;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.ShapeImpl;
import melons.innocent.testkit.LaidMeshed;

/**
 * A piece of the road's shape as a mesh: a box its six faces, a solid laid along a line as that solid is. The
 * road is made of those two and nothing else; any other shape is refused.
 *
 * @param shape the piece's shape
 */
record Meshed(ShapeImpl<?> shape) {

    /** The shape as a mesh, in its own frame. */
    Mesh formed() {
        return switch (shape) {
            case Box box -> new Cuboid(box.across(), box.up(), box.along()).formed();
            case Laid laid -> new LaidMeshed(laid).formed();
            default -> throw new IllegalArgumentException("a shape the road is not made of: " + shape);
        };
    }
}
