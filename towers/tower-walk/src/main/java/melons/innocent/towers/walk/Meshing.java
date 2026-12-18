package melons.innocent.towers.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.form.Block;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * What makes a thing's mesh: from how its faces are laid out and from nothing else of it, so it makes one for anything
 * that offers that, whatever kind of thing it is. Each piece is a box whose faces each lay their material's pattern as
 * that face lies, counted in the thing's own frame, so a wall's courses run level round it and on from piece to piece.
 */
record Meshing(Looks looks, Surfaced surfaces) {

    /** What it needs to be told of a thing. */
    Needs needs() {
        return new Needs(new Askers.MeshGenerator(), Set.of(new Aspects.SurfaceLayout()));
    }

    /** The pieces of a thing whose faces are {@code faces}, each in its material's look. */
    List<Whole.Piece> pieces(final Faces faces) {
        final List<Whole.Piece> pieces = new ArrayList<>();
        for (final Panel panel : faces.panels()) {
            final Bounds box = panel.box();
            final Vec3 least = new Vec3(box.least().across(), box.least().up(), box.least().along());
            final Vec3 most = new Vec3(box.most().across(), box.most().up(), box.most().along());
            pieces.add(new Whole.Piece(looks.of(surfaces.of((Material) panel.cover().material())), new Vec3(
                    panel.cover().red(), panel.cover().green(), panel.cover().blue()), new Block(least, most).formed(),
                    new Mat4()));
        }
        return pieces;
    }
}
