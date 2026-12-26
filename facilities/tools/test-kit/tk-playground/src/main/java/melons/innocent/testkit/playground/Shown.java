package melons.innocent.testkit.playground;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Box;
import melons.innocent.testkit.LaidMeshed;

import java.util.List;

/**
 * Pieces as they are seen: each the shape it is as a thing of the core's world, where it stands, and all of them one
 * mesh. Every piece stands unturned, a solid laid along a line saying itself where it is.
 *
 * @param pieces the pieces
 */
record Shown(List<Piece> pieces) {

    Mesh mesh() {
        return new Merged(pieces.stream().map(piece -> {
            final Spot at = piece.placed().at();
            return new Merged.Placed(formed(piece), new Mat4(new Vec3(at.across(), at.up(), at.along())));
        }).toList()).mesh();
    }

    private Mesh formed(final Piece piece) {
        return switch (piece.rigid().shape()) {
            case Box box -> new Cuboid(box.across(), box.up(), box.along()).formed();
            case Laid laid -> new LaidMeshed(laid).formed();
            default -> throw new IllegalArgumentException("a shape the playground does not draw: " + piece);
        };
    }
}
