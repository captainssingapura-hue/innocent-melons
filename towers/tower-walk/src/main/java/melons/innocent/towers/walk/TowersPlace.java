package melons.innocent.towers.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.faces.Faces;
import melons.innocent.towers.core.Matrix;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The matrix of towers on the card, on concrete: each tower one mesh made from how its faces and its panels' are laid
 * out, towers laid out alike sharing one. Nothing here knows what a tower is, or what state a panel is in.
 */
final class TowersPlace implements Place {

    /** How far the ground reaches each way and how thick it is, in centimetres. */
    private static final double GROUND = 200_000;
    private static final double THICK = 100;

    /** One tower's mesh, and where each tower of it stands. */
    private record Stood(Whole whole, Copies copies) {
    }

    private final List<Stood> all = new ArrayList<>();
    private final String said;
    private Looks looks;
    private Shaped ground;
    private Looked paved;

    TowersPlace(final Card card, final Laid laid, final Stand stand) {
        try {
            looks = new Looks(card, laid);
            final Surfaced surfaces = new Surfaced();
            final Meshing meshing = new Meshing(looks, surfaces);
            stand.fits(meshing.needs());
            paved = looks.of(surfaces.of(new Materials.Concrete()));
            ground = new Shaped(card, laid, new Cuboid(2 * GROUND, THICK, 2 * GROUND).formed(), false);
            final Map<Faces, List<Mat4>> alike = new HashMap<>();
            stand.matrix().stood().forEach(one -> alike.computeIfAbsent(stand.faces(one), any -> new ArrayList<>())
                    .add(new Mat4(new Vec3(one.across(), 0, one.along()))));
            long triangles = 0;
            for (final Map.Entry<Faces, List<Mat4>> one : alike.entrySet()) {
                final Whole whole = new Whole(card, laid, meshing.pieces(one.getKey()));
                all.add(new Stood(whole, card.copies(laid, one.getValue().size()).filled(one.getValue().stream()
                        .map(placed -> new Filling(laid.copy()).with("copied", placed.columns())).toList())));
                triangles += (long) whole.triangles() * one.getValue().size();
            }
            said = said(stand, triangles);
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private String said(final Stand stand, final long triangles) {
        final StringBuilder lines = new StringBuilder(stand.matrix().stood().size() + " towers of one skeleton, as "
                + all.size() + " meshes, " + triangles + " triangles in " + all.stream().mapToInt(one ->
                one.whole().draws()).sum() + " draws");
        String row = "";
        for (final Matrix.Stood one : stand.matrix().stood()) {
            lines.append(one.row().equals(row) ? ", " : "\n" + one.row() + ": ").append(one.said());
            row = one.row();
        }
        return lines.toString();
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
    public void drawn(final Pass pass, final Camera camera) {
        paved.drawn(pass, ground, new Mat4(new Vec3(0, -THICK / 2, 0)), camera, 1);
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
        if (ground != null) {
            ground.close();
            ground = null;
        }
        if (looks != null) {
            looks.close();
            looks = null;
        }
    }
}
