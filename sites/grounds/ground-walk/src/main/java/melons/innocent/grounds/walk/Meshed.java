package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.form.Block;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * What makes a thing's mesh from how its faces are laid out and from nothing else of it: a box to each flat piece, its
 * pattern lying as each face lies, and two triangles to each patch of a sheet, its pattern laid as on the flat.
 */
public record Meshed(Looks looks, Surfaced surfaces) {

    public List<Whole.Piece> pieces(final Faces faces) {
        final List<Whole.Piece> pieces = new ArrayList<>();
        for (final Panel panel : faces.panels()) {
            final Bounds box = panel.box();
            pieces.add(piece(panel.cover(), new Block(new Vec3(box.least().across(), box.least().up(),
                    box.least().along()), new Vec3(box.most().across(), box.most().up(), box.most().along()))
                    .formed()));
        }
        for (final Sheet sheet : faces.sheets()) {
            if (!sheet.patches().isEmpty()) {
                pieces.add(piece(sheet.cover(), formed(sheet)));
            }
        }
        return pieces;
    }

    /** A mesh as a piece in what covers it. It asks the card for the look, so it is for the card's thread alone. */
    public Whole.Piece piece(final Cover cover, final Mesh mesh) {
        return new Whole.Piece(looks.of(surfaces.of((Material) cover.material())), new Vec3(cover.red(), cover.green(),
                cover.blue()), mesh, new Mat4());
    }

    /** A sheet as a mesh: no card is asked, so it may be made on any thread. */
    public Mesh formed(final Sheet sheet) {
        return formed(sheet.patches(), at -> new Vec3(at.across(), at.along(), at.up()));
    }

    /** Patches as a mesh, {@code on} saying where on its surface each corner is. */
    Mesh formed(final List<Patch> patches, final Function<Spot, Vec3> on) {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (final Patch patch : patches) {
            int first = -1;
            for (int corner = 0; corner < 4; corner++) {
                final Spot at = patch.corners().get(corner);
                final Spot faces = patch.facings().get(corner);
                final int point = forming.point(new Vec3(at.across(), at.up(), at.along()), new Vec3(faces.across(),
                        faces.up(), faces.along()), on.apply(at));
                first = corner == 0 ? point : first;
            }
            forming.faced(first, first + 1, first + 2);
            forming.faced(first, first + 2, first + 3);
        }
        return forming.formed();
    }
}
