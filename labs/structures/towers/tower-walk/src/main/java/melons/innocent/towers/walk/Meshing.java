package melons.innocent.towers.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;

import java.util.List;
import java.util.Set;

/**
 * What makes a thing's mesh: from how its faces are laid out and from nothing else of it, so it makes one for anything
 * that offers that, whatever kind of thing it is ({@link Meshed}).
 */
public record Meshing(Looks looks, Surfaced surfaces) {

    /** What it needs to be told of a thing. */
    public Needs needs() {
        return new Needs(new Askers.MeshGenerator(), Set.of(new Aspects.SurfaceLayout()));
    }

    /** The pieces of a thing whose faces are {@code faces}, each in its material's look. */
    public List<Whole.Piece> pieces(final Faces faces) {
        return new Meshed(faces).pieces().stream().map(this::piece).toList();
    }

    private Whole.Piece piece(final Meshed.Piece piece) {
        final Cover cover = piece.cover();
        return new Whole.Piece(looks.of(surfaces.of((Material) cover.material())), new Vec3(cover.red(),
                cover.green(), cover.blue()), piece.mesh(), new Mat4());
    }
}
