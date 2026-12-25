package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Material;

/**
 * A part before it has points or a frame of its own: its form where it stands in what it is a part of.
 *
 * @param name   what it is called
 * @param group  what it is shown and hidden with
 * @param kind   what kind of part it is
 * @param paired whether there is one on each side, this the right one
 * @param of     what it is made of
 * @param form   its form
 */
record Piece(String name, Group group, Leaf<?> kind, boolean paired, Material of, Mesh form) {

    /** One of what a body stands on or is made round. */
    Piece(final String name, final Leaf<?> kind, final boolean paired, final Material of, final Mesh form) {
        this(name, Group.UNDERBODY, kind, paired, of, form);
    }
}
