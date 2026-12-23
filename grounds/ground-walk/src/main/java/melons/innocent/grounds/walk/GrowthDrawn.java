package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Pictures;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The stand-ins for what grows on a land, on the card. Its trees are drawn as {@link WoodsDrawn} has them: each where
 * it stands, or, further off, a cell of them at a time as one sheet that wears a bake of them. What grows low is each
 * sort once, and each patch a copy of its sort where it lies: the land is taken in cells 250 m each way and a cell's
 * copies of a sort are drawn together, only while the eye is near enough ({@code -Dland.growth.low=}, metres: 700
 * unless said); beyond that the land's own cover is what is seen, and none of it casts a shadow. Nothing here is in
 * anybody's way.
 */
public final class GrowthDrawn implements AutoCloseable {

    private record Cell(Growing sort, double across, double along, Copies copies) {
    }

    private static final double CELL = 25_000;

    private final Map<Growing, Whole> wholes = new EnumMap<>(Growing.class);
    private final List<Cell> cells = new ArrayList<>();
    private final Looks looks;
    private final WoodsDrawn woods;
    private final int grown;
    private final double low = Double.parseDouble(System.getProperty("land.growth.low", "700")) * 100;

    public GrowthDrawn(final Card card, final Laid laid, final Relief land) {
        this.looks = new Looks(card, laid);
        final List<Grown> all = land.heights().map(heights -> heights.grown(land::high)).orElse(List.of());
        this.grown = all.size();
        final Looked render = looks.of(new Surfaced().of(new Materials.Render()));
        final Map<String, List<Grown>> gathered = new TreeMap<>();
        all.stream().filter(one -> !one.sort().tree()).forEach(one -> gathered.computeIfAbsent(one.sort().ordinal()
                + " " + (long) Math.floor(one.foot().across() / CELL) + " " + (long) Math.floor(one.foot().along()
                        / CELL), key -> new ArrayList<>()).add(one));
        final TreesFormed formed = new TreesFormed();
        for (final Map.Entry<String, List<Grown>> cell : gathered.entrySet()) {
            final Growing sort = cell.getValue().getFirst().sort();
            wholes.computeIfAbsent(sort, made -> new Whole(card, laid, new GrowthFormed().of(made).stream().map(
                    part -> new Whole.Piece(render, part.tint(), part.mesh(), new Mat4())).toList()));
            final Spot first = cell.getValue().getFirst().foot();
            cells.add(new Cell(sort, (Math.floor(first.across() / CELL) + 0.5) * CELL, (Math.floor(first.along()
                    / CELL) + 0.5) * CELL, card.copies(laid, cell.getValue().size()).filled(cell.getValue().stream()
                            .map(one -> new Filling(laid.copy()).with("copied", formed.placed(one).columns()))
                            .toList()).standing(false)));
        }
        this.woods = new WoodsDrawn(card, laid, land, all);
    }

    /** How many things grow. */
    public int grown() {
        return grown;
    }

    /** Made ready for a frame seen by {@code camera}, before any of it is drawn. */
    public void readied(final Camera camera) {
        woods.readied(camera.eye());
    }

    /** Whether everything the last view wants is on the card. */
    public boolean settled() {
        return woods.settled();
    }

    /** The stack of pictures its far woods wear, where they wear any. */
    public Optional<Pictures> pictures() {
        return woods.pictures();
    }

    /** What may be set of it while it is walked. */
    public List<Dial> dials() {
        return woods.dials();
    }

    /** What it has to say of what it holds on the card, on a line of its own. */
    public String said() {
        return woods.said();
    }

    /** What grows near enough to the eye, drawn. */
    public void drawn(final Pass pass, final Camera camera) {
        woods.drawn(pass, camera);
        for (final Cell cell : cells) {
            if (Math.hypot(camera.eye().x() - cell.across(), camera.eye().z() - cell.along()) <= low + CELL) {
                wholes.get(cell.sort()).drawn(pass, camera, cell.copies());
            }
        }
    }

    @Override
    public void close() {
        woods.close();
        cells.forEach(cell -> cell.copies().close());
        cells.clear();
        wholes.values().forEach(Whole::close);
        wholes.clear();
        looks.close();
    }
}
