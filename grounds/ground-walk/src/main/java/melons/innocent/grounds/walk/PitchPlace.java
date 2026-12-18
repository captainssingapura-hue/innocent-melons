package melons.innocent.grounds.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Block;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.index.Bounds;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The fixtures on the card, and the ground they stand on or in, drawn as the slab with pits that it is: each one mesh
 * made from how its faces and its fittings' are laid out, every piece a box whose faces lay their material's pattern
 * as they lie. Nothing here knows what a pitch is.
 */
final class PitchPlace implements Place {

    private record Drawn(Whole whole, Copies copies) {
    }

    private final List<Drawn> all = new ArrayList<>();
    private final Optional<Engines> walking;
    private final Dial figure = new Dial("The figure", List.of("the bot", "the robot dog"),
            "dog".equals(System.getProperty("pitch.figure", "bot")) ? 1 : 0);
    private final String said;
    private Looks looks;
    private Looked paved;

    PitchPlace(final Card card, final Laid laid, final melons.innocent.grounds.walk.Laid pitches,
               final Optional<Engines> walking) {
        this.walking = walking;
        try {
            looks = new Looks(card, laid);
            final Surfaced surfaces = new Surfaced();
            pitches.fits(new Needs(new Askers.MeshGenerator(), Set.of(new Aspects.SurfaceLayout())));
            paved = looks.of(surfaces.of(new Materials.Concrete()));
            final List<Whole.Piece> slabs = new ArrayList<>();
            for (final Bounds slab : pitches.yard().pieces()) {
                slabs.add(new Whole.Piece(paved, new Vec3(1, 1, 1), new Block(new Vec3(slab.least().across(),
                        slab.least().up(), slab.least().along()), new Vec3(slab.most().across(), slab.most().up(),
                        slab.most().along())).formed(), new Mat4()));
            }
            all.add(new Drawn(new Whole(card, laid, slabs), card.copies(laid, 1).filled(List.of(new Filling(
                    laid.copy()).with("copied", new Mat4().columns())))));
            final StringBuilder lines = new StringBuilder();
            for (final melons.innocent.grounds.walk.Laid.Stood one : pitches.stood()) {
                final List<Whole.Piece> pieces = new ArrayList<>();
                for (final Panel panel : pitches.faces(one).panels()) {
                    final Bounds box = panel.box();
                    pieces.add(new Whole.Piece(looks.of(surfaces.of((Material) panel.cover().material())), new Vec3(
                            panel.cover().red(), panel.cover().green(), panel.cover().blue()), new Block(new Vec3(
                            box.least().across(), box.least().up(), box.least().along()), new Vec3(box.most().across(),
                            box.most().up(), box.most().along())).formed(), new Mat4()));
                }
                for (final Sheet sheet : pitches.faces(one).sheets()) {
                    if (!sheet.patches().isEmpty()) {
                        pieces.add(new Whole.Piece(looks.of(surfaces.of((Material) sheet.cover().material())),
                                new Vec3(sheet.cover().red(), sheet.cover().green(), sheet.cover().blue()),
                                formed(sheet), new Mat4()));
                    }
                }
                all.add(new Drawn(new Whole(card, laid, pieces), card.copies(laid, 1).filled(List.of(new Filling(
                        laid.copy()).with("copied", new Mat4(new Vec3(one.at().across(), one.at().up(),
                        one.at().along())).columns())))));
                final Bounds box = pitches.box(one);
                lines.append(lines.isEmpty() ? "" : "\n").append(String.format("%s, %.0f by %.0f m and %.2f m deep in"
                        + " %d pieces, %s", one.existence().id().address(), (box.most().along() - box.least().along())
                        / 100, (box.most().across() - box.least().across()) / 100, (box.most().up() - box.least().up())
                        / 100, pitches.pieces(one).all().size(), one.said()));
            }
            said = lines.toString();
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /**
     * A sheet as a mesh: two triangles a patch, each point facing as the sheet says, its pattern laid as on the flat.
     */
    private Mesh formed(final Sheet sheet) {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (final Patch patch : sheet.patches()) {
            int first = -1;
            for (int corner = 0; corner < 4; corner++) {
                final Spot at = patch.corners().get(corner);
                final Spot faces = patch.facings().get(corner);
                final int point = forming.point(new Vec3(at.across(), at.up(), at.along()), new Vec3(faces.across(),
                        faces.up(), faces.along()), new Vec3(at.across(), at.along(), at.up()));
                first = corner == 0 ? point : first;
            }
            forming.faced(first, first + 1, first + 2);
            forming.faced(first, first + 2, first + 3);
        }
        return forming.formed();
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public boolean onTheFlat() {
        return false;
    }

    @Override
    public String said() {
        return said;
    }

    @Override
    public List<Dial> dials() {
        return walking.isPresent() ? List.of(figure) : List.of();
    }

    @Override
    public void readied(final Camera camera) {
        walking.ifPresent(engines -> engines.chosen(figure.step()));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        all.forEach(one -> one.whole().drawn(pass, camera, one.copies()));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        all.forEach(one -> one.whole().seenThrough(pass, camera, one.copies()));
    }

    @Override
    public void close() {
        all.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        all.clear();
        if (looks != null) {
            looks.close();
            looks = null;
        }
    }
}
