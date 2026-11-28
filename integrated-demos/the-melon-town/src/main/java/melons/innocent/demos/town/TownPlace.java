package melons.innocent.demos.town;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;
import melons.innocent.demos.village.BuiltDrawn;

import java.util.List;
import java.util.Locale;
import java.util.SortedSet;

/**
 * Melon town as a map to look round: its roads drawn as the village draws a building, each street and each
 * part of the elevated road a thing of its own, and its housing drawn as copies of its few designs, which may be
 * drawn down-sampled. Round the figure flying about, every cell of the spatial index it reaches into is drawn, the
 * metre cells and the ten-metre cells, a metre cell red where something has a block in it; and the place says what
 * is in them and what the figure meets. No engine of the game is attached: what keeps the figure out of the
 * blocks of flats is the flight's own, asked of the same index.
 */
public final class TownPlace implements Place {

    /**
     * How small a solid of a building is left out, in centimetres, unless {@code -Dtown.finest=} says: none. Leaving
     * out what is small takes a block of flats' walls between its windows before its floors, so it is drawn as a
     * stack of plates; whole, the town holds the screen's rate.
     */
    private static final double FINEST = 0;

    /** How many names a line says. */
    private static final int NAMED = 12;

    private final Town town;
    private final Indexed indexed;
    private BuiltDrawn roads;
    private HousingDrawn housing;
    private CellsDrawn cells;
    /** Where the feet of the one flying about are. */
    private Spot feet = new Spot(0, 0, 0);

    /** Melon town, a kilometre across. */
    public TownPlace(final Card card, final Laid laid) {
        this(card, laid, new Town());
    }

    /** The town said. */
    public TownPlace(final Card card, final Laid laid, final Town town) {
        this(card, laid, town, new Indexed(town));
    }

    /** The town said, in the index it was already entered into. */
    TownPlace(final Card card, final Laid laid, final Town town, final Indexed indexed) {
        this.town = town;
        this.indexed = indexed;
        try {
            this.roads = new BuiltDrawn(card, laid, town.roadsBuilt());
            this.cells = new CellsDrawn(card, laid);
            this.housing = new HousingDrawn(card, laid, town.designs(), town.housing(),
                    Double.parseDouble(System.getProperty("town.finest", String.valueOf(FINEST))));
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public void moving(final Motion observer) {
        feet = observer.at();
    }

    @Override
    public String said() {
        final String line = System.lineSeparator();
        final Bounds figure = indexed.figure(feet);
        final SortedSet<String> met = indexed.met(figure);
        return "Melon town: " + Math.round(town.cell() / 100) + " m across, " + town.housing().size()
                + " blocks of flats, " + town.roads().streets().size() + " stretches of street and an elevated road; "
                + housing.triangles() / 1_000 + " thousand triangles of housing" + line
                + "The index, blocks at each level, stepping by ten to a metre: " + indexed.said() + line
                + String.format(Locale.ENGLISH, "The figure's feet are at %.1f, %.1f, %.1f m (across, up, along)",
                        feet.across() / 100, feet.up() / 100, feet.along() / 100) + line
                + listed("10 m", indexed.cells(figure, CellsDrawn.LARGE), indexed.in(figure, CellsDrawn.LARGE)) + line
                + listed("1 m", indexed.cells(figure, CellsDrawn.SMALL), met) + line
                + (met.isEmpty() ? "The figure meets nothing, by the metre blocks"
                        : "THE FIGURE MEETS, by the metre blocks: " + String.join(", ", met));
    }

    /** The cells of a size the figure reaches into and what the figure meets in them, said in a line. */
    private String listed(final String size, final List<Bounds> reached, final SortedSet<String> names) {
        final String from = "It reaches into " + reached.size() + (reached.size() == 1 ? " cell of " : " cells of ")
                + size + "; in them it meets ";
        if (names.isEmpty()) {
            return from + "nothing";
        }
        final String some = String.join(", ", names.stream().limit(NAMED).toList());
        return from + names.size() + (names.size() == 1 ? " thing: " : " things: ") + some
                + (names.size() > NAMED ? ", and " + (names.size() - NAMED) + " more" : "");
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        roads.drawn(pass, camera);
        housing.drawn(pass, camera);
        if (pass.gathers()) {
            return;
        }
        final Bounds figure = indexed.figure(feet);
        for (final Bounds cell : indexed.cells(figure, CellsDrawn.LARGE)) {
            cells.large(pass, camera, cell);
        }
        for (final Bounds cell : indexed.cells(figure, CellsDrawn.SMALL)) {
            cells.small(pass, camera, cell, !indexed.in(cell.middle(), CellsDrawn.SMALL).isEmpty());
        }
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        roads.seenThrough(pass, camera);
        housing.seenThrough(pass, camera);
    }

    @Override
    public void close() {
        if (cells != null) {
            cells.close();
            cells = null;
        }
        if (housing != null) {
            housing.close();
            housing = null;
        }
        if (roads != null) {
            roads.close();
            roads = null;
        }
    }
}
