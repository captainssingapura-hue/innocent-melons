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

import java.util.SortedSet;

/**
 * Melon town as a map to look round: its roads drawn as the village draws a building, each street and each
 * part of the elevated road a thing of its own, and its housing drawn as copies of its few designs, which may be
 * drawn down-sampled.
 * No engine is attached: nothing is in anybody's way.
 */
public final class TownPlace implements Place {

    /**
     * How small a solid of a building is left out, in centimetres, unless {@code -Dtown.finest=} says: none. Leaving
     * out what is small takes a block of flats' walls between its windows before its floors, so it is drawn as a
     * stack of plates; whole, the town holds the screen's rate.
     */
    private static final double FINEST = 0;

    /** How far over its feet the one flying about is taken to be, in centimetres, and how many names a line says. */
    private static final double MIDDLE = 100;
    private static final int NAMED = 12;

    private final Town town;
    private BuiltDrawn roads;
    private HousingDrawn housing;
    private CellsDrawn cells;
    private final Indexed indexed;
    /** Where the one flying about is: a metre over its feet. */
    private Spot at = new Spot(0, MIDDLE, 0);

    /** Melon town, a kilometre across. */
    public TownPlace(final Card card, final Laid laid) {
        this(card, laid, new Town());
    }

    /** The town said. */
    public TownPlace(final Card card, final Laid laid, final Town town) {
        this.town = town;
        this.indexed = new Indexed(town, Boolean.parseBoolean(System.getProperty("town.parts", "true")));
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
        at = observer.at().plus(new Spot(0, MIDDLE, 0));
    }

    @Override
    public String said() {
        final String line = System.lineSeparator();
        return "Melon town: " + Math.round(town.cell() / 100) + " m across, " + town.housing().size()
                + " blocks of flats, " + town.roads().streets().size() + " stretches of street and an elevated road; "
                + housing.triangles() / 1_000 + " thousand triangles of housing" + line
                + "The index, stepping by ten to a metre: " + indexed.said() + line
                + String.format(java.util.Locale.ENGLISH, "The figure is at %.1f, %.1f, %.1f m (across, up, along)",
                        at.across() / 100, at.up() / 100, at.along() / 100) + line
                + listed("its 10 m cell", indexed.cell(at, CellsDrawn.LARGE), indexed.in(at, CellsDrawn.LARGE)) + line
                + listed("its 1 m cell", indexed.cell(at, CellsDrawn.SMALL), indexed.in(at, CellsDrawn.SMALL));
    }

    /** {@code cell} and what is in it, said in a line: every name, up to {@link #NAMED} of them. */
    private String listed(final String called, final Bounds cell, final SortedSet<String> names) {
        final String from = String.format(java.util.Locale.ENGLISH, "%s, from %.0f, %.0f, %.0f m: ", called,
                cell.least().across() / 100, cell.least().up() / 100, cell.least().along() / 100);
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
        cells.drawn(pass, camera, indexed.cell(at, CellsDrawn.SMALL), indexed.cell(at, CellsDrawn.LARGE));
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
