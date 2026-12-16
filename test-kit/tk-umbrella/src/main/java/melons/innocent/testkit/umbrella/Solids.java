package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Boxed;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * What the engine is told of an umbrella object, as one mesh in the object's own frame: each solid of it by its own
 * shape. A box is drawn as one; any other shape by asking it, as an engine does. A space is not solid, and an object
 * that is all space has no mesh.
 *
 * @param umbrella the object
 */
record Solids(Umbrella umbrella) {

    /** How many cells the longest way of a shape that is no box is cut into to be drawn. */
    private static final int CELLS = 128;

    Optional<Mesh> mesh() {
        return mesh(Set.of());
    }

    /** It without the parts that {@code without} lead down to, which are drawn apart. */
    Optional<Mesh> mesh(final Set<List<String>> without) {
        final List<Merged.Placed> boxes = new ArrayList<>();
        gathered(umbrella, new Frame(), List.of(), without, boxes);
        return boxes.isEmpty() ? Optional.empty() : Optional.of(new Merged(boxes).mesh());
    }

    private void gathered(final Umbrella whole, final Frame frame, final List<String> way,
                          final Set<List<String>> without, final List<Merged.Placed> boxes) {
        if (without.contains(way)) {
            return;
        }
        if (whole.form().isPresent()) {
            boxes.add(shown(whole.form().get(), whole.bounds(), frame));
            return;
        }
        whole.parts(whole.bounds()).forEach(name -> {
            final Umbrella.Fitted part = whole.part(name);
            final List<String> down = new ArrayList<>(way);
            down.add(name);
            gathered(part.umbrella(), frame.with(part.stands()), down, without, boxes);
        });
    }

    private Merged.Placed shown(final Form form, final Bounds bounds, final Frame frame) {
        if (form instanceof Boxed(Bounds box)) {
            final Spot size = box.most().minus(box.least());
            return new Merged.Placed(new Cuboid(size.across(), size.up(), size.along()).formed(),
                    matrix(frame.with(new Frame(box.middle()))));
        }
        return new Merged.Placed(new Contoured(form, bounds, CELLS).mesh(), matrix(frame));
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
