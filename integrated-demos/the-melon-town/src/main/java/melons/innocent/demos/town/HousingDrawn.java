package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.building.bench.LabLooks;
import melons.innocent.building.walk.Doorless;
import melons.innocent.building.walk.Meshed;
import melons.innocent.forms.Facets;

import java.util.ArrayList;
import java.util.List;

/**
 * The town's buildings on the card, down-sampled: every solid no bigger than {@code finest} centimetres any way is left
 * out, so that nothing is at nothing. A building that stands once is merged with all the others that do. One of which
 * there are many is put there once, a mesh to each coat, each building of that design a copy of it. So a draw is for a
 * coat of the town, or a coat of a design of which there are many, and never for a building. The glass is drawn after
 * all else.
 */
final class HousingDrawn implements AutoCloseable {

    /** The name of the field a copy is told where it stands by. */
    private static final String COPIED = "copied";

    /** One coat of one design of which there are many. */
    private record Coated(Looked looked, Vec3 tint, Shaped shaped, Copies copies) {
    }

    private final Merging merging;
    private final List<Copies> copied = new ArrayList<>();
    private final List<Coated> coats = new ArrayList<>();
    private long triangles;

    /** Those of {@code town}, put with whatever else {@code merging} has, which is to be sent when all is put. */
    HousingDrawn(final Card card, final Laid laid, final Town town, final double finest, final Merging merging,
                 final LabLooks lab) {
        this.merging = merging;
        try {
            for (int design = 0; design < town.designs().size(); design++) {
                final int which = design;
                final List<Mat4> placed = town.housing().stream().filter(block -> block.design() == which)
                        .map(block -> block.built().placed()).toList();
                final Facets facets = new Facets(new Doorless(town.designs().get(design).structure()).solids(), finest);
                if (placed.size() == 1) {
                    facets.sheets().forEach((coat, sheet) -> {
                        final LabLooks.Told told = lab.told(coat);
                        merging.put(told.surface(), told.tint(), new Meshed(sheet).mesh(), placed.getFirst());
                    });
                } else if (!placed.isEmpty()) {
                    many(card, laid, facets, placed, lab);
                }
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private void many(final Card card, final Laid laid, final Facets facets, final List<Mat4> placed,
                      final LabLooks lab) {
        final Copies copies = card.copies(laid, placed.size()).filled(placed.stream().map(one ->
                new Filling(laid.copy()).with(COPIED, one.columns())).toList());
        copied.add(copies);
        facets.sheets().forEach((coat, sheet) -> {
            final LabLooks.Told told = lab.told(coat);
            coats.add(new Coated(merging.look(told.surface()), told.tint(), new Shaped(card, laid,
                    new Meshed(sheet).mesh()), copies));
            triangles += (long) sheet.triangles() * placed.size();
        });
    }

    /** How many triangles those are drawn with of which there are many. */
    long triangles() {
        return triangles;
    }

    /** Those of which there are many, but their glass. */
    void drawn(final Pass pass, final Camera camera) {
        drawn(pass, camera, false);
    }

    /** Their glass. */
    void seenThrough(final Pass pass, final Camera camera) {
        drawn(pass, camera, true);
    }

    private void drawn(final Pass pass, final Camera camera, final boolean clear) {
        for (final Coated coat : coats) {
            if (coat.looked().seenThrough() == clear) {
                coat.looked().drawn(pass, coat.shaped(), new Mat4(), camera, 1, coat.tint(), coat.copies());
            }
        }
    }

    @Override
    public void close() {
        coats.forEach(coat -> coat.shaped().close());
        copied.forEach(Copies::close);
        coats.clear();
        copied.clear();
    }
}
