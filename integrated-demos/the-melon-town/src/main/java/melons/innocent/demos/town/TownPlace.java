package melons.innocent.demos.town;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;
import melons.innocent.demos.village.BuiltDrawn;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Melon town as a map to look round: its roads drawn as the village draws a building, each street and each
 * part of the elevated road a thing of its own, and its housing drawn as copies of its few designs, which may be
 * drawn down-sampled. Round every figure flying about, each cell of the spatial index it reaches into is drawn, the
 * metre cells and the ten-metre cells, a metre cell red where something has a block in it; and the place says what
 * is in them and what the figures meet. The cells may be hidden, and how many fly may be changed, each by a list in
 * the walk's window. No engine of the game is attached: what keeps a figure out of the blocks of flats and the
 * elevated road is the flight's own, asked of the same index.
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
    private final Group group;
    private final Engines walking;
    /** Whether the cells are drawn, and how many fly: each a list in the walk's window. */
    private final Dial lines;
    private final Dial sized;
    /** How big the figures are, in hundredths of their full size: a slider in the walk's window. */
    private final Dial size;
    /** How fast a full jump straight up leaves the ground, in metres a second: a slider too. */
    private final Dial jump;
    /** Which figure it is: the bot, or the robot dog. */
    private final Dial figure;
    private BuiltDrawn roads;
    private HousingDrawn housing;
    private CellsDrawn cells;
    /** Where the feet of the one flown are. */
    private Spot feet = new Spot(0, 0, 0);

    /** Melon town, a kilometre across. */
    public TownPlace(final Card card, final Laid laid) {
        this(card, laid, new Town());
    }

    /** The town said. */
    public TownPlace(final Card card, final Laid laid, final Town town) {
        this(card, laid, town, new Indexed(town));
    }

    private TownPlace(final Card card, final Laid laid, final Town town, final Indexed indexed) {
        this(card, laid, town, indexed, new Group(new KeptOut(indexed), 1),
                new Engines(indexed, List.of(new SurfaceWalk(indexed), new FourWalk(indexed))));
    }

    /** The town said, in the index it was already entered into, with the group that flies in it. */
    TownPlace(final Card card, final Laid laid, final Town town, final Indexed indexed, final Group group,
              final Engines walking) {
        this.walking = walking;
        this.town = town;
        this.indexed = indexed;
        this.group = group;
        final List<String> sizes = List.of("1", "10", "25", "50", "100");
        final List<String> kinds = List.of("the bot", "the robot dog");
        this.figure = new Dial("The figure", kinds,
                "dog".equals(System.getProperty("town.figure", "bot")) ? 1 : 0);
        this.lines = new Dial("The cells of the index", List.of("shown", "hidden"),
                "hidden".equals(System.getProperty("town.cells", "shown")) ? 1 : 0);
        this.sized = new Dial("Figures in the group", sizes,
                Math.max(0, sizes.indexOf(String.valueOf(group.size()))));
        this.size = new Dial("The figures' size, percent of full", 20, 100,
                Double.parseDouble(System.getProperty("town.size", "100")));
        this.jump = new Dial("The jump: straight up from a stand, metres a second", 2, 8,
                Double.parseDouble(System.getProperty("town.jump", "4")));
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
    public List<Dial> dials() {
        return List.of(figure, lines, sized, size, jump);
    }

    @Override
    public void readied(final Camera camera) {
        group.sized(Integer.parseInt(sized.steps().get(sized.step())));
        group.scaled(size.value() / 100);
        indexed.sized(size.value() / 100);
        walking.chosen(figure.step());
        walking.jumping(jump.value() * 100);
    }

    @Override
    public void moving(final Motion observer) {
        feet = observer.at();
    }

    /** The box round every figure: the one flown first, then each of its group. */
    private List<Bounds> figures() {
        final List<Bounds> figures = new ArrayList<>();
        figures.add(indexed.figure(feet));
        for (final Vec3 follower : group.followers()) {
            figures.add(indexed.figure(new Spot(follower.x(), follower.y(), follower.z())));
        }
        return figures;
    }

    /** Every cell of {@code size} that any of {@code figures} reaches into, each once. */
    private Set<Bounds> reached(final List<Bounds> figures, final double size) {
        final Set<Bounds> reached = new LinkedHashSet<>();
        for (final Bounds figure : figures) {
            reached.addAll(indexed.cells(figure, size));
        }
        return reached;
    }

    @Override
    public String said() {
        final String line = System.lineSeparator();
        final List<Bounds> figures = figures();
        final long began = System.nanoTime();
        final SortedSet<String> coarse = new TreeSet<>();
        final SortedSet<String> met = new TreeSet<>();
        int meeting = 0;
        for (final Bounds figure : figures) {
            coarse.addAll(indexed.in(figure, CellsDrawn.LARGE));
            final SortedSet<String> one = indexed.met(figure);
            meeting += one.isEmpty() ? 0 : 1;
            met.addAll(one);
        }
        final double micros = (System.nanoTime() - began) / 1_000.0;
        return "Melon town: " + Math.round(town.cell() / 100) + " m across, " + town.housing().size()
                + " blocks of flats, " + town.roads().streets().size() + " stretches of street, an elevated road and "
                + town.roads().spirals().size() + " spiral ramps; "
                + housing.triangles() / 1_000 + " thousand triangles of housing" + line
                + "The index, blocks at each level, stepping by ten to a metre: " + indexed.said() + line
                + walking.said() + line
                + String.format(Locale.ENGLISH, "%d flying; the feet of the one flown are at %.1f, %.1f, %.1f m"
                        + " (across, up, along); asking the index of them all took %.0f millionths of a second",
                        figures.size(), feet.across() / 100, feet.up() / 100, feet.along() / 100, micros) + line
                + listed("10 m", reached(figures, CellsDrawn.LARGE).size(), coarse) + line
                + listed("1 m", reached(figures, CellsDrawn.SMALL).size(), met) + line
                + (met.isEmpty() ? "None of them meets anything, by the metre blocks"
                        : meeting + " OF THEM MEET SOMETHING, by the metre blocks: " + String.join(", ", met));
    }

    /** How many cells of a size the figures reach into and what they meet in them, said in a line. */
    private String listed(final String size, final int reached, final SortedSet<String> names) {
        final String from = "They reach into " + reached + (reached == 1 ? " cell of " : " cells of ")
                + size + "; in them they meet ";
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
        if (pass.gathers() || lines.step() != 0) {
            return;
        }
        final List<Bounds> figures = figures();
        for (final Bounds cell : reached(figures, CellsDrawn.LARGE)) {
            cells.large(pass, camera, cell);
        }
        for (final Bounds cell : reached(figures, CellsDrawn.SMALL)) {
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
