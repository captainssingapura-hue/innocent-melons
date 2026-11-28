package melons.innocent.demos.town;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.building.bench.LabLooks;
import melons.innocent.building.walk.Doorless;
import melons.innocent.building.walk.Meshed;
import melons.innocent.forms.Facets;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The town's housing on the card, down-sampled: every solid of a design no bigger than {@code finest} centimetres
 * any way is left out, a sill, a frame, a rail, so a building is drawn as its larger parts. Each design is put on
 * the card once so, a mesh for each coat it is finished in, and
 * every building of that design is a copy of it: so the whole housing is a draw for each design and coat, however
 * many buildings there are. A look for each coat is made once and shared by every design finished in it. What is
 * seen through, the glass, is drawn after all else.
 */
final class HousingDrawn implements AutoCloseable {

    /** The name of the field a copy is told where it stands by. */
    private static final String COPIED = "copied";

    /** One coat of one design: its look, its mesh, and the copies of the design it is drawn as. */
    private record Coated(Looked looked, Shaped shaped, Copies copies, boolean clear) {
    }

    private final Map<Facets.Coat, Looked> looks = new HashMap<>();
    private final List<Shaped> shapes = new ArrayList<>();
    private final List<Copies> copied = new ArrayList<>();
    private final List<Coated> coats = new ArrayList<>();
    /** How many triangles the whole housing is drawn with. */
    private long triangles;

    HousingDrawn(final Card card, final Laid laid, final List<Structure> designs,
                 final List<Housing.Block> housing, final double finest) {
        final LabLooks lab = new LabLooks();
        try {
            for (int design = 0; design < designs.size(); design++) {
                final int which = design;
                final List<Filling> placed = housing.stream().filter(block -> block.design() == which)
                        .map(block -> new Filling(laid.copy()).with(COPIED, block.built().placed().columns()))
                        .toList();
                if (placed.isEmpty()) {
                    continue;
                }
                final Copies copies = card.copies(laid, placed.size()).filled(placed);
                copied.add(copies);
                new Facets(new Doorless(designs.get(design)).solids(), finest).sheets().forEach((coat, sheet) -> {
                    final Surface surface = lab.surface(coat);
                    final Looked looked = looks.computeIfAbsent(coat, unseen -> new Looked(card, new Look(laid,
                            surface)));
                    final Shaped shaped = new Shaped(card, laid, new Meshed(sheet).mesh());
                    triangles += sheet.triangles() * placed.size();
                    shapes.add(shaped);
                    coats.add(new Coated(looked, shaped, copies, surface.seenThrough()));
                });
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** How many triangles the whole housing is drawn with. */
    long triangles() {
        return triangles;
    }

    /** Every building but its glass. */
    void drawn(final Pass pass, final Camera camera) {
        drawn(pass, camera, false);
    }

    /** Every building's glass. */
    void seenThrough(final Pass pass, final Camera camera) {
        drawn(pass, camera, true);
    }

    private void drawn(final Pass pass, final Camera camera, final boolean clear) {
        for (final Coated coat : coats) {
            if (coat.clear() == clear) {
                coat.looked().drawn(pass, coat.shaped(), new Mat4(), camera, 1, new Vec3(1, 1, 1), coat.copies());
            }
        }
    }

    @Override
    public void close() {
        shapes.forEach(Shaped::close);
        copied.forEach(Copies::close);
        looks.values().forEach(Looked::close);
        shapes.clear();
        copied.clear();
        looks.clear();
        coats.clear();
    }
}
