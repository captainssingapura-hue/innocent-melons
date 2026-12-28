package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.form.Block;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A thing's faces as meshes, one to each piece of them, before anything is said of what draws them. Each flat piece is
 * a box whose faces each lay their material's pattern as that face lies, counted in the thing's own frame, so a wall's
 * courses run level round it and on from piece to piece; each sheet is its patches, two triangles to each, lit as its
 * corners say it faces, the pattern of one that stands upright facing across lying on it as on such a face of a box,
 * so a gable's courses go on from the wall under it.
 *
 * @param faces how they are laid out
 */
public record Meshed(Faces faces) {

    /** How nearly straight across each corner of a patch faces, for it to be of a face square to that way. */
    private static final double ACROSS = 0.999;

    /** One piece: what it is of, and its mesh in the thing's own frame. */
    public record Piece(Cover cover, Mesh mesh) {
    }

    /** Each piece, the flat ones first. */
    public List<Piece> pieces() {
        final List<Piece> pieces = new ArrayList<>();
        faces.panels().forEach(panel -> pieces.add(new Piece(panel.cover(), new Block(vec(panel.box().least()),
                vec(panel.box().most())).formed())));
        faces.sheets().stream().filter(sheet -> !sheet.patches().isEmpty())
                .forEach(sheet -> pieces.add(new Piece(sheet.cover(), formed(sheet))));
        return pieces;
    }

    /** A sheet as a mesh, each patch two triangles wound as its corners face. */
    private Mesh formed(final Sheet sheet) {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (final Patch patch : sheet.patches()) {
            final boolean across = patch.facings().stream().allMatch(way -> Math.abs(way.across()) > ACROSS);
            int first = -1;
            for (int corner = 0; corner < 4; corner++) {
                final Vec3 at = vec(patch.corners().get(corner));
                final int point = forming.point(at, vec(patch.facings().get(corner)), across
                        ? new Vec3(at.z(), at.y(), at.x()) : at);
                first = corner == 0 ? point : first;
            }
            forming.faced(first, first + 1, first + 2);
            forming.faced(first, first + 2, first + 3);
        }
        return forming.formed();
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along());
    }
}
