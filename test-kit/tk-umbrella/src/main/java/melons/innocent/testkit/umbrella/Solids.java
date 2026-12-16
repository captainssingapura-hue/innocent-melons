package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What the engine sees of an umbrella object, as one mesh in the object's own frame: each solid part that has no parts
 * of its own, as the box it is. A space is not solid, and an object that is all space has no mesh.
 *
 * @param umbrella the object
 */
record Solids(Umbrella umbrella) {

    Optional<Mesh> mesh() {
        final List<Merged.Placed> boxes = new ArrayList<>();
        gathered(umbrella, new Frame(), boxes);
        return boxes.isEmpty() ? Optional.empty() : Optional.of(new Merged(boxes).mesh());
    }

    private void gathered(final Umbrella whole, final Frame frame, final List<Merged.Placed> boxes) {
        final List<String> parts = whole.parts(whole.bounds());
        if (parts.isEmpty() && whole.space().isEmpty()) {
            final Bounds box = whole.bounds();
            final Spot size = box.most().minus(box.least());
            boxes.add(new Merged.Placed(new Cuboid(size.across(), size.up(), size.along()).formed(),
                    matrix(frame.with(new Frame(box.middle())))));
        }
        parts.forEach(name -> {
            final Umbrella.Fitted part = whole.part(name);
            gathered(part.umbrella(), frame.with(part.stands()), boxes);
        });
    }

    /** What takes a spot of {@code frame} to where it is in the outer one. */
    Mat4 matrix(final Frame frame) {
        final Turn back = frame.turned().back();
        return new Mat4(way(frame.at())).times(new Mat4(way(back.turned(new Spot(1, 0, 0))),
                way(back.turned(new Spot(0, 1, 0))), way(back.turned(new Spot(0, 0, 1)))));
    }

    private Vec3 way(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along());
    }
}
