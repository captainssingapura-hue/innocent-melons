package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.visibility.Columns;
import melons.innocent.grounds.core.Ground;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What a block's patches are drawn in: each ground's own surface, or, far off, the one picture of the land's ground
 * ({@link FarGround}). Every look is asked of the card before any block is worked out, so the rest is for any thread.
 */
final class Dressed {

    private final Meshed meshed;
    private final FarGround far;
    private final Map<Cover, Looked> looked = new HashMap<>();

    Dressed(final Meshed meshed, final FarGround far) {
        this.meshed = meshed;
        this.far = far;
        for (final Ground ground : Ground.values()) {
            if (ground != Ground.NOTHING) {
                looks(ground.cover());
                looks(ground.floor());
            }
        }
    }

    private void looks(final Cover cover) {
        looked.computeIfAbsent(cover, one -> meshed.piece(one, new Forming(new Vec3(0, 0, 0)).formed()).look());
    }

    private boolean seenThrough(final Cover cover) {
        return looked.get(cover).seenThrough();
    }

    /** How high a block is surely solid: as its surface lies seen from above, but for what of it is seen through. */
    Columns solid(final Block block, final Spot base, final Map<Cover, List<Patch>> grounds) {
        final Columns solid = new Columns(block.across(), block.along(), block.size());
        grounds.forEach((cover, patches) -> {
            if (!seenThrough(cover)) {
                patches.stream().filter(this::top).forEach(patch -> solid.covered(base, patch.corners()));
            }
        });
        return solid;
    }

    /** Patches as pieces to be drawn, each kind of ground in its own surface. */
    List<Whole.Piece> near(final Map<Cover, List<Patch>> grounds) {
        final List<Whole.Piece> pieces = new ArrayList<>();
        grounds.forEach((cover, patches) -> add(pieces, looked.get(cover), cover, patches.isEmpty() ? List.of() : List
                .of(meshed.formed(new Sheet(patches, cover)))));
        return pieces;
    }

    /**
     * The same of a block far off, standing at {@code base} on {@code land}: its surface and what hangs from it wear
     * the picture; the land's cut face, which looks out to the side, is of the rock it is.
     */
    List<Whole.Piece> far(final Map<Cover, List<Patch>> grounds, final Stacked land, final Spot base) {
        final GroundPainted painted = new GroundPainted(land.relief());
        final List<Whole.Piece> pieces = new ArrayList<>();
        grounds.forEach((cover, patches) -> {
            final List<Patch> tops = patches.stream().filter(this::top).toList();
            final List<Patch> cut = patches.stream().filter(patch -> !top(patch)).toList();
            add(pieces, far.look(cover), new Cover(cover.material()), tops.isEmpty() ? List.of() : List.of(meshed
                    .formed(tops, at -> painted.on(at.plus(base)))));
            add(pieces, looked.get(cover), cover, cut.isEmpty() ? List.of() : List.of(meshed.formed(new Sheet(cut,
                    cover))));
        });
        return pieces;
    }

    private boolean top(final Patch patch) {
        return patch.facings().stream().anyMatch(way -> way.up() > 0);
    }

    private void add(final List<Whole.Piece> pieces, final Looked look, final Cover cover, final List<Mesh> meshes) {
        meshes.forEach(mesh -> pieces.add(new Whole.Piece(look, new Vec3(cover.red(), cover.green(), cover.blue()),
                mesh, new Mat4())));
    }
}
