package melons.innocent.frame.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A piece of a trailer's frame before it is welded to any other: its forms where they stand in the frame.
 *
 * @param name   what it is called
 * @param kind   what kind of part it is
 * @param group  what it belongs to
 * @param made   what it is made of, and whether its skin is bare
 * @param paired whether there is one each side, this the right one
 * @param open   where something not of the frame is joined to it, by name
 * @param forms  its forms, each closed
 */
record TrailerPiece(String name, Leaf<?> kind, Group group, Made made, boolean paired, Map<String, Vec3> open,
                    List<Mesh> forms) {

    TrailerPiece {
        forms = List.copyOf(forms);
    }

    /** One of the frame's own steel. */
    TrailerPiece(final String name, final Leaf<?> kind, final boolean paired, final Mesh... forms) {
        this(name, kind, Group.FRAME, paired, List.of(forms));
    }

    /** One of steel, bare if it is not of the {@code group} the frame is; nothing else joined to it. */
    TrailerPiece(final String name, final Leaf<?> kind, final Group group, final boolean paired,
                 final List<Mesh> forms) {
        this(name, kind, group, new Made(Material.STEEL, group != Group.FRAME), paired, new LinkedHashMap<>(), forms);
    }

    /** It as a part, joined at {@code points}; the {@code root} of the frame, or put together from that. */
    Part part(final Map<String, Vec3> points, final boolean root) {
        final Making making = new Making(made);
        final Mesh form = new Shapes(8).joined(forms);
        return (root ? making.root(name, group, points, form) : making.part(name, group, paired, points, form))
                .as(kind);
    }
}
