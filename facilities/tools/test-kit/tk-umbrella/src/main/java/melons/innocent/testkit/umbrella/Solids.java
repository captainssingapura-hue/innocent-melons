package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxed;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * What the engine is told of an umbrella object, as one mesh in the object's own frame: each solid of it by its own
 * shape. A box and a solid of flat faces are drawn as they are; any other shape by asking it, as an engine does. A space is not solid, and an object
 * that is all space has no mesh.
 *
 * @param umbrella the object
 */
public record Solids(Umbrella umbrella) {

    /** How many cells the longest way of a shape that is no box is cut into to be drawn. */
    private static final int CELLS = 128;

    /** All of it; nothing, where it is all space. */
    public Optional<Mesh> mesh() {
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
        if (form instanceof Faceted faceted) {
            return new Merged.Placed(flat(faceted), matrix(frame));
        }
        return new Merged.Placed(new Contoured(form, bounds, CELLS).mesh(), matrix(frame));
    }

    /** A solid of flat faces: it bulges everywhere, so each of them is a fan from its first corner. */
    private Mesh flat(final Faceted solid) {
        final Spot middle = solid.bounds().middle();
        final Forming forming = new Forming(new Vec3(middle.across(), middle.up(), middle.along()));
        for (final List<Spot> corners : solid.faces()) {
            final Spot out = corners.get(1).minus(corners.get(0)).cross(corners.get(2).minus(corners.get(0)));
            final int first = corners.stream().mapToInt(at -> forming.point(new Vec3(at.across(), at.up(), at.along()),
                    new Vec3(out.across(), out.up(), out.along()))).toArray()[0];
            for (int corner = 1; corner + 1 < corners.size(); corner++) {
                forming.faced(first, first + corner, first + corner + 1);
            }
        }
        return forming.formed();
    }

    /** What takes a spot of {@code frame} to where it is in the outer one. */
    Mat4 matrix(final Frame frame) {
        return new Stands(frame).matrix();
    }
}
