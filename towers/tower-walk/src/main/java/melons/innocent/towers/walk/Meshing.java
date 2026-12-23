package melons.innocent.towers.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.form.Block;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * What makes a thing's mesh: from how its faces are laid out and from nothing else of it, so it makes one for anything
 * that offers that, whatever kind of thing it is. Each piece is a box whose faces each lay their material's pattern as
 * that face lies, counted in the thing's own frame, so a wall's courses run level round it and on from piece to piece;
 * each sheet is its patches, two triangles to each, lit as its corners say it faces, the pattern of one that stands
 * upright facing across lying on it as on such a face of a box, so a gable's courses go on from the wall under it.
 */
public record Meshing(Looks looks, Surfaced surfaces) {

    /** How nearly straight across each corner of a patch faces, for it to be of a face square to that way. */
    private static final double ACROSS = 0.999;

    /** What it needs to be told of a thing. */
    public Needs needs() {
        return new Needs(new Askers.MeshGenerator(), Set.of(new Aspects.SurfaceLayout()));
    }

    /** The pieces of a thing whose faces are {@code faces}, each in its material's look. */
    public List<Whole.Piece> pieces(final Faces faces) {
        final List<Whole.Piece> pieces = new ArrayList<>();
        for (final Panel panel : faces.panels()) {
            final Bounds box = panel.box();
            final Vec3 least = new Vec3(box.least().across(), box.least().up(), box.least().along());
            final Vec3 most = new Vec3(box.most().across(), box.most().up(), box.most().along());
            pieces.add(piece(panel.cover(), new Block(least, most).formed()));
        }
        for (final Sheet sheet : faces.sheets()) {
            if (!sheet.patches().isEmpty()) {
                pieces.add(piece(sheet.cover(), formed(sheet)));
            }
        }
        return pieces;
    }

    private Whole.Piece piece(final Cover cover, final Mesh mesh) {
        return new Whole.Piece(looks.of(surfaces.of((Material) cover.material())), new Vec3(cover.red(),
                cover.green(), cover.blue()), mesh, new Mat4());
    }

    /** A sheet as a mesh, each patch two triangles wound as its corners face. */
    private Mesh formed(final Sheet sheet) {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (final Patch patch : sheet.patches()) {
            final boolean across = patch.facings().stream().allMatch(way -> Math.abs(way.across()) > ACROSS);
            int first = -1;
            for (int corner = 0; corner < 4; corner++) {
                final Spot at = patch.corners().get(corner);
                final Spot faces = patch.facings().get(corner);
                final int point = forming.point(new Vec3(at.across(), at.up(), at.along()), new Vec3(faces.across(),
                        faces.up(), faces.along()), across ? new Vec3(at.along(), at.up(),
                        at.across()) : new Vec3(at.across(), at.up(), at.along()));
                first = corner == 0 ? point : first;
            }
            forming.faced(first, first + 1, first + 2);
            forming.faced(first, first + 2, first + 3);
        }
        return forming.formed();
    }
}
