package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The stand-ins for what grows on a land, on the card: each sort once, and each tree or patch a copy of its sort where
 * it stands. The land is taken in cells 250 m each way and a cell's copies of a sort are drawn together, only while
 * the eye is near enough for that sort ({@code -Dland.growth.trees=} and {@code land.growth.low=}, metres: 4,000 and
 * 700 unless said); beyond that the land's own cover is what is seen. Trees in the cells nearest the eye stand for
 * rays, so they cast shadows; the rest and all that grows low do not. Nothing of it is in anybody's way.
 */
public final class GrowthDrawn implements AutoCloseable {

    private record Cell(Growing sort, double across, double along, Copies copies) {
    }

    private static final double CELL = 25_000;
    /** How near a cell of trees must be for its trees to cast shadows. */
    private static final double SHADOWS = 30_000;

    private final Map<Growing, Whole> wholes = new EnumMap<>(Growing.class);
    private final List<Cell> cells = new ArrayList<>();
    private final Looks looks;
    private final int grown;
    private final double trees = Double.parseDouble(System.getProperty("land.growth.trees", "4000")) * 100;
    private final double low = Double.parseDouble(System.getProperty("land.growth.low", "700")) * 100;

    public GrowthDrawn(final Card card, final Laid laid, final Relief land) {
        this.looks = new Looks(card, laid);
        final List<Grown> all = land.heights().map(heights -> heights.grown(land::high)).orElse(List.of());
        this.grown = all.size();
        final Looked render = looks.of(new Surfaced().of(new Materials.Render()));
        final Map<String, List<Grown>> gathered = new TreeMap<>();
        for (final Grown one : all) {
            gathered.computeIfAbsent(one.sort().ordinal() + " " + (long) Math.floor(one.foot().across() / CELL) + " "
                    + (long) Math.floor(one.foot().along() / CELL), key -> new ArrayList<>()).add(one);
        }
        for (final Map.Entry<String, List<Grown>> cell : gathered.entrySet()) {
            final Growing sort = cell.getValue().getFirst().sort();
            wholes.computeIfAbsent(sort, made -> new Whole(card, laid, new GrowthFormed().of(made).stream().map(
                    part -> new Whole.Piece(render, part.tint(), part.mesh(), new Mat4())).toList()));
            final Spot first = cell.getValue().getFirst().foot();
            cells.add(new Cell(sort, (Math.floor(first.across() / CELL) + 0.5) * CELL, (Math.floor(first.along()
                    / CELL) + 0.5) * CELL, card.copies(laid, cell.getValue().size()).filled(cell.getValue().stream()
                            .map(one -> new Filling(laid.copy()).with("copied", placed(one).columns())).toList())
                    .standing(false)));
        }
    }

    /** Where a thing stands: sized, turned about its own upright, stood as it stands, then moved to its foot. */
    public Mat4 placed(final Grown one) {
        final Vec3 up = new Vec3(one.up().across(), one.up().up(), one.up().along());
        final Vec3 right = up.cross(new Vec3(0, 0, 1)).unit();
        final Vec3 ahead = right.cross(up);
        final Mat4 stood = new Mat4(new double[] {right.x(), up.x(), ahead.x(), 0, right.y(), up.y(), ahead.y(), 0,
                right.z(), up.z(), ahead.z(), 0, 0, 0, 0, 1});
        return new Mat4(new Vec3(one.foot().across(), one.foot().up() + (one.sort().tree() ? 0 : 3), one.foot()
                .along())).times(stood).times(new Turned(new Vec3(0, 1, 0), one.turned()).matrix()).times(new Sized(
                        one.sized()).matrix());
    }

    /** How many things grow. */
    public int grown() {
        return grown;
    }

    /** What grows near enough to the eye, drawn. */
    public void drawn(final Pass pass, final Camera camera) {
        for (final Cell cell : cells) {
            final double away = Math.hypot(camera.eye().x() - cell.across(), camera.eye().z() - cell.along());
            if (away <= (cell.sort().tree() ? trees : low) + CELL) {
                cell.copies().standing(cell.sort().tree() && away <= SHADOWS);
                wholes.get(cell.sort()).drawn(pass, camera, cell.copies());
            }
        }
    }

    @Override
    public void close() {
        cells.forEach(cell -> cell.copies().close());
        cells.clear();
        wholes.values().forEach(Whole::close);
        wholes.clear();
        looks.close();
    }
}
