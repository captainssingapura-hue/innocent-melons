package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.PlantMock;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Snowfall;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The stand-ins for what grows on a land, on the card. Its trees are drawn as {@link WoodsDrawn} has them: each where
 * it stands, or, further off, a cell of them at a time as one sheet that wears a bake of them. What grows low is each
 * sort once, and each patch a copy of its sort where it lies: the land is taken in cells 250 m each way and a cell's
 * copies of a sort are drawn together, only while the eye is near enough ({@link Reach}); beyond that the land's
 * own cover is what is seen, and none of it casts a shadow. Nothing here is in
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
    private final double low;

    /** What grows on {@code land}, its far woods' baked pictures among those of {@code gallery}. */
    public GrowthDrawn(final Card card, final Laid laid, final Relief land, final Gallery gallery) {
        this(card, laid, land, gallery, new Reach());
    }

    /** The same, drawn as it is out to {@code reach}. */
    public GrowthDrawn(final Card card, final Laid laid, final Relief land, final Gallery gallery,
                       final Reach reach) {
        this(card, laid, land, land.heights().map(heights -> heights.grown(land::high)).orElse(List.of()), gallery,
                reach);
    }

    /** {@code all} that is to grow on {@code land}. */
    public GrowthDrawn(final Card card, final Laid laid, final Relief land, final List<Grown> all,
                       final Gallery gallery, final Reach reach) {
        this.low = reach.low() * 100;
        this.looks = new Looks(card, laid);
        this.grown = all.size();
        final Looked render = looks.of(new Surfaced().of(new Materials.Render()));
        final Map<String, List<Grown>> gathered = new TreeMap<>();
        // under snow nothing low shows: no crop, grass or shrub is drawn
        final boolean snowed = new Snowfall().lies();
        all.stream().filter(one -> !snowed && !one.sort().tree()).forEach(one -> gathered.computeIfAbsent(one.sort().ordinal()
                + " " + (long) Math.floor(one.foot().across() / CELL) + " " + (long) Math.floor(one.foot().along()
                        / CELL), key -> new ArrayList<>()).add(one));
        final TreesFormed formed = new TreesFormed();
        for (final Map.Entry<String, List<Grown>> cell : gathered.entrySet()) {
            final Growing sort = cell.getValue().getFirst().sort();
            wholes.computeIfAbsent(sort, made -> new Whole(card, laid, new PlantMock(made.sheet()).far().stream().map(
                    part -> new Whole.Piece(render, part.tint(), part.mesh(), new Mat4())).toList()));
            final Spot first = cell.getValue().getFirst().foot();
            cells.add(new Cell(sort, (Math.floor(first.across() / CELL) + 0.5) * CELL, (Math.floor(first.along()
                    / CELL) + 0.5) * CELL, card.copies(laid, cell.getValue().size()).filled(cell.getValue().stream()
                            .map(one -> laid.copied(formed.placed(one)))
                            .toList()).standing(false)));
        }
        // in winter the broadleaves are bare and the conifers pines, and none of them is these to be drawn
        final boolean winter = "winter".equals(System.getProperty("land.growth.woods"));
        this.woods = new WoodsDrawn(card, laid, land, winter ? List.of() : all, gallery, reach);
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
