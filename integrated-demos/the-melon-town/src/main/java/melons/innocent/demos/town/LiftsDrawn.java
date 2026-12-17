package melons.innocent.demos.town;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.lifts.linings.Clad;
import melons.innocent.lifts.linings.Lined;
import melons.innocent.lifts.models.PassengerLift;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Well;
import melons.innocent.testkit.umbrella.Dressed;
import melons.innocent.testkit.umbrella.Stands;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A town's lifts on the card. Those that are in the scene are drawn where that has them, cars, doors and all. Of every
 * other building the doors are drawn shut, all of a design's as one mesh to each material and colour; and what is round
 * every doorway is drawn with all else that stands still.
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
    private final Merging merging;
    private final Map<Material, Surface> surfaces = new HashMap<>();
    private final List<Coat> coats = new ArrayList<>();
    private List<String> in = List.of();

    LiftsDrawn(final Card card, final Laid laid, final Town town, final TownLifts lifts,
               final Merging merging) {
        this.merging = merging;
        this.card = card;
        this.laid = laid;
        this.town = town;
        this.lifts = lifts;
        this.moving = new Dressed(card, laid);
        try {
            for (int design = 0; design < town.designs().size(); design++) {
                made(design);
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private void made(final int design) {
        final Map<Alike, List<Merged.Placed>> leaves = new LinkedHashMap<>();
        final List<Mat4> stood = town.housing().stream().filter(block -> block.design() == design)
                .map(block -> block.built().placed()).toList();
        for (final Well well : town.designs().get(design).structure().wells()) {
            final Frame stands = new Frame(new Spot(well.across(), 0, well.along()), well.turned());
            for (final Deriving.Placed placed : new Deriving(well.bank()).lifts()) {
                final Frame shaft = stands.with(new Frame(new Spot(placed.across(), 0, 0)));
                final Umbrella lift = new PassengerLift(placed.lift()).made();
                for (final Clad.Piece piece : new Clad(new Lined(placed.lift(), well.wall()).facings()).pieces()) {
                    if (piece.with().isEmpty()) {
                        final Mat4 there = new Stands(shaft).matrix();
                        stood.forEach(block -> merging.put(surface(piece.of()), piece.tint(), piece.mesh(),
                                block.times(there)));
                    } else if (!piece.with().contains(PassengerLift.CAR)) {
                        leaves.computeIfAbsent(new Alike(piece.of(), piece.tint()), any -> new ArrayList<>()).add(
                                new Merged.Placed(piece.mesh(), new Stands(shaft.with(lift.part(piece.with().getFirst())
                                        .stands())).matrix()));
                    }
                }
            }
        }
        leaves.forEach((alike, pieces) -> {
            coats.add(new Coat(design, merging.look(surface(alike.of())), new Shaped(card, laid,
                    new Merged(pieces).mesh()), card.copies(laid, Math.max(1, stood.size())), alike.tint()));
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
