package melons.innocent.demos.town;

import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.building.Structure;
import melons.innocent.building.bench.LabLooks;
import melons.innocent.building.walk.Doorless;
import melons.innocent.building.walk.Meshed;
import melons.innocent.demos.village.Built;
import melons.innocent.forms.Facets;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * The town's buildings and its roads on the card, each design one mesh with its colours in its points, and each
 * building a copy of its design's. So a building stands in the way of the sun as one thing, and may be drawn, or not,
 * by itself. What never moves of its lifts is drawn with it.
 */
final class BuildingsDrawn implements AutoCloseable {

    /** The name of the field a copy is told where it stands by. */
    private static final String COPIED = "copied";

    /** A design, and every one there is of it. */
    private record Stood(Whole whole, Copies copies) {
    }

    private final Card card;
    private final Laid laid;
    private final Looks looks;
    private final LabLooks lab = new LabLooks();
    private final List<Stood> all = new ArrayList<>();
    private long triangles;

    /**
     * Those of {@code town}, every solid no bigger than {@code finest} centimetres left out, drawn in
     * {@code looks}; what is round its lifts in {@code linings}.
     */
    BuildingsDrawn(final Card card, final Laid laid, final Town town, final List<Landings> landings,
                   final double finest, final Looks looks, final Surfaced linings) {
        this.card = card;
        this.laid = laid;
        this.looks = looks;
        try {
            for (int design = 0; design < town.designs().size(); design++) {
                final int which = design;
                final List<Whole.Piece> pieces = pieces(new Facets(new Doorless(town.designs().get(design)
                        .structure()).solids(), finest));
                landings.get(design).round().forEach(at -> pieces.add(new Whole.Piece(looks.of(linings.of(
                        at.piece().of())), at.piece().tint(), at.piece().mesh(), at.placed())));
                stood(pieces, town.housing().stream().filter(block -> block.design() == which)
                        .map(block -> block.built().placed()).toList());
            }
            // a street that is the same as another is a copy of it
            final Map<Structure, List<Built>> streets = new IdentityHashMap<>();
            town.laidOut().forEach(one -> streets.computeIfAbsent(one.structure(), any -> new ArrayList<>()).add(one));
            streets.values().forEach(alike -> stood(pieces(new Facets(alike.getFirst().solids(), 0)), alike.stream()
                    .map(Built::placed).toList()));
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private List<Whole.Piece> pieces(final Facets facets) {
        final List<Whole.Piece> pieces = new ArrayList<>();
        facets.sheets().forEach((coat, sheet) -> {
            final LabLooks.Told told = lab.told(coat);
            pieces.add(new Whole.Piece(looks.of(told.surface()), new Vec3(1, 1, 1),
                    told.mesh(new Meshed(sheet).mesh()), new Mat4()));
        });
        return pieces;
    }

    private void stood(final List<Whole.Piece> pieces, final List<Mat4> placed) {
        if (placed.isEmpty()) {
            return;
        }
        final Whole whole = new Whole(card, laid, pieces);
        all.add(new Stood(whole, card.copies(laid, placed.size()).filled(placed.stream().map(one ->
                new Filling(laid.copy()).with(COPIED, one.columns())).toList())));
        triangles += (long) whole.triangles() * placed.size();
    }

    /** How many triangles they are drawn with. */
    long triangles() {
        return triangles;
    }

    /** How many draws they take. */
    int draws() {
        return all.stream().mapToInt(one -> one.whole().draws()).sum();
    }

    /** All of them but their glass. */
    void drawn(final Pass pass, final Camera camera) {
        each((whole, copies) -> whole.drawn(pass, camera, copies));
    }

    /** Their glass. */
    void seenThrough(final Pass pass, final Camera camera) {
        each((whole, copies) -> whole.seenThrough(pass, camera, copies));
    }

    private void each(final BiConsumer<Whole, Copies> drawing) {
        all.forEach(one -> drawing.accept(one.whole(), one.copies()));
    }

    @Override
    public void close() {
        all.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        all.clear();
    }
}
