package melons.innocent.demos.town;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.scene.Scene;
import melons.innocent.testkit.umbrella.Dressed;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A town's lifts on the card. Those that are in the scene are drawn where that has them, cars, doors and all. Of every
 * other building the doors are drawn shut, all of a design's as one mesh to each material and colour.
 */
final class LiftsDrawn implements AutoCloseable {

    private static final String COPIED = "copied";

    /** What is drawn together: one material, in one colour. */
    private record Alike(Material of, Vec3 tint) {
    }

    /** All the landings of one design in one material. */
    private record Coat(int design, Looked look, Shaped shape, Copies copies, Vec3 tint) {
    }

    private final Card card;
    private final Laid laid;
    private final Town town;
    private final TownLifts lifts;
    private final Dressed moving;
    private final Looks looks;
    private final Map<Material, Surface> surfaces = new HashMap<>();
    private final List<Coat> coats = new ArrayList<>();
    private List<String> in = List.of();

    LiftsDrawn(final Card card, final Laid laid, final Town town, final TownLifts lifts,
               final List<Landings> landings, final Looks looks) {
        this.looks = looks;
        this.card = card;
        this.laid = laid;
        this.town = town;
        this.lifts = lifts;
        this.moving = new Dressed(card, laid);
        try {
            for (int design = 0; design < town.designs().size(); design++) {
                made(design, landings.get(design));
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private void made(final int design, final Landings landings) {
        final Map<Alike, List<Merged.Placed>> leaves = new LinkedHashMap<>();
        landings.doors().forEach(at -> leaves.computeIfAbsent(new Alike(at.piece().of(), at.piece().tint()),
                any -> new ArrayList<>()).add(new Merged.Placed(at.piece().mesh(), at.placed())));
        final int many = (int) town.housing().stream().filter(block -> block.design() == design).count();
        leaves.forEach((alike, pieces) -> {
            coats.add(new Coat(design, looks.of(surface(alike.of())), new Shaped(card, laid,
                    new Merged(pieces).mesh()), card.copies(laid, Math.max(1, many)), alike.tint()));
            filled(coats.getLast());
        });
    }

    private Surface surface(final Material of) {
        return surfaces.computeIfAbsent(of, new Shades()::of);
    }

    /** A copy for each building of the design whose lifts are not in the scene. */
    private void filled(final Coat coat) {
        coat.copies().filled(town.housing().stream().filter(block -> block.design() == coat.design()
                && !lifts.in(block)).map(block -> new Filling(laid.copy()).with(COPIED, block.built().placed()
                .columns())).toList());
    }

    /** They are as {@code scene} has them from now on. */
    void readied(final Scene scene) {
        final List<String> now = List.copyOf(lifts.worn().keySet());
        if (!now.equals(in)) {
            in = now;
            coats.forEach(this::filled);
        }
        moving.readied(lifts.worn(), scene);
    }

    void drawn(final Pass pass, final Camera camera) {
        // doors that are shut, deep in a building, cast no shadow that anybody sees
        if (!pass.gathers()) {
            coats.stream().filter(coat -> coat.copies().count() > 0).forEach(coat -> coat.look().drawn(pass,
                    coat.shape(), new Mat4(), camera, 1, coat.tint(), coat.copies()));
        }
        moving.drawn(pass, camera, false);
    }

    @Override
    public void close() {
        moving.close();
        coats.forEach(coat -> {
            coat.shape().close();
            coat.copies().close();
        });
        coats.clear();
    }
}
