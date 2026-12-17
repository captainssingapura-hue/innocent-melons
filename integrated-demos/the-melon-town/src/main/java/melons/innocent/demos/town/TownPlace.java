package melons.innocent.demos.town;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;
import melons.innocent.testkit.umbrella.AtWork;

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
 * metre cells and the ten-metre cells, a metre cell red where something solid is in it; and the place says what
 * is in them and what the figures meet. The cells may be hidden, and how many fly may be changed, each by a list in
 * the walk's window. All of that, and what keeps a figure out and bears it, is asked of the town as one scene.
 */
public final class TownPlace implements Place {

    /**
     * How small a solid of a building is left out, in centimetres, unless {@code -Dtown.finest=} says: none. Leaving
     * out what is small takes a block of flats' walls between its windows before its floors, so it is drawn as a
     * stack of plates; whole, the town holds the screen's rate.
     */
    private static final double FINEST = 0;

    /** How far its ground reaches each way, on past the town to the skyline, and how thick it is, in centimetres. */
    private static final double GROUND = 500_000;
    private static final double THICK = 100;

    /** How many names a line says. */
    private static final int NAMED = 12;

    private final Town town;
    private final InScene setting;
    private final Cells reaching = new Cells();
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
    /** What everything that stands in it is drawn in. */
    private Looks looks;
    private BuildingsDrawn buildings;
    /** The ground it stands on, its top where height is nothing. */
    private Shaped ground;
    private Looked paved;
    private DoorsDrawn doors;
    private LiftsDrawn lifts;
    private CellsDrawn cells;
    /** Where the feet of the one flown are. */
    private Spot feet = new Spot(0, 0, 0);

    /** Melon town, a kilometre across. */
    public TownPlace(final Card card, final Laid laid) {
        this(card, laid, new Town());
    }

    /** The town said. */
    public TownPlace(final Card card, final Laid laid, final Town town) {
        this(card, laid, new TownScene(town));
    }

    private TownPlace(final Card card, final Laid laid, final TownScene town) {
        this(card, laid, town, new InScene(town.scene()));
    }

    private TownPlace(final Card card, final Laid laid, final TownScene town, final InScene setting) {
        this(card, laid, town, setting, new Group(new KeptOut(setting), 1),
                new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting))),
                new TownLifts(town.town(), AtWork.FIGURE));
    }

    /** The town said, gone about in {@code setting}, which is a scene of it, with the group that flies in it. */
    TownPlace(final Card card, final Laid laid, final TownScene scene, final InScene setting, final Group group,
              final Engines walking, final TownLifts installed) {
        this.walking = walking;
        this.town = scene.town();
        this.setting = setting;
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
            this.looks = new Looks(card, laid);
            this.paved = looks.of(installed.surfaces().of(new Materials.Concrete()));
            // as large as it is drawn, and not stretched to be, so that its slabs are their own size; for no ray
            this.ground = new Shaped(card, laid, new Cuboid(2 * GROUND, THICK, 2 * GROUND).formed(), false);
            final List<Landings> landings = town.designs().stream().map(design -> new Landings(design.structure()))
                    .toList();
            this.cells = new CellsDrawn(card, laid);
            this.buildings = new BuildingsDrawn(card, laid, town, landings,
                    Double.parseDouble(System.getProperty("town.finest", String.valueOf(FINEST))), looks,
                    installed.surfaces());
            this.doors = new DoorsDrawn(card, laid, scene);
            this.lifts = new LiftsDrawn(card, laid, town, installed, landings, looks);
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
        setting.sized(size.value() / 100);
        doors.readied(setting.scene());
        lifts.readied(setting.scene());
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
        figures.add(setting.figure(feet));
        for (final Vec3 follower : group.followers()) {
            figures.add(setting.figure(new Spot(follower.x(), follower.y(), follower.z())));
        }
        return figures;
    }

    /** Every cell of {@code size} that any of {@code figures} reaches into, each once. */
    private Set<Bounds> reached(final List<Bounds> figures, final double size) {
        final Set<Bounds> reached = new LinkedHashSet<>();
        for (final Bounds figure : figures) {
            reached.addAll(reaching.cells(figure, size));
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
            coarse.addAll(near(figure, CellsDrawn.LARGE));
            final SortedSet<String> one = setting.barring(figure);
            meeting += one.isEmpty() ? 0 : 1;
            met.addAll(one);
        }
        final double micros = (System.nanoTime() - began) / 1_000.0;
        return "Melon town: " + Math.round(town.cell() / 100) + " m across, " + town.housing().size()
                + " buildings, " + town.roads().streets().size() + " stretches of street, an elevated road and "
                + town.roads().spirals().size() + " spiral ramps; "
                + buildings.triangles() / 1_000 + " thousand triangles of buildings and roads and "
                + doors.triangles() / 1_000 + " thousand of doors" + line
                + "One scene of " + setting.scene().things().size() + " things, "
                + setting.scene().stated().size() + " doors not shut" + line
                + walking.said() + line
                + String.format(Locale.ENGLISH, "%d flying; the feet of the one flown are at %.1f, %.1f, %.1f m"
                        + " (across, up, along); asking the scene of them all took %.0f millionths of a second",
                        figures.size(), feet.across() / 100, feet.up() / 100, feet.along() / 100, micros) + line
                + listed("10 m", reached(figures, CellsDrawn.LARGE).size(), coarse) + line
                + listed("1 m", reached(figures, CellsDrawn.SMALL).size(), met) + line
                + (met.isEmpty() ? "None of them meets anything"
                        : meeting + " OF THEM MEET SOMETHING: " + String.join(", ", met));
    }

    /**
     * What has anything solid, as near as its box tells, in the cells of {@code size} that {@code figure} reaches into.
     */
    private SortedSet<String> near(final Bounds figure, final double size) {
        final SortedSet<String> names = new TreeSet<>();
        reaching.cells(figure, size).forEach(cell -> setting.scene()
                .solids(new melons.innocent.core.scene.Place(cell), 0).forEach(path -> names.add(path.thing())));
        return names;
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

    /** It brings its own, of concrete: a town is paved between its buildings. */
    @Override
    public boolean onTheFlat() {
        return false;
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        if (!pass.gathers()) {
            paved.drawn(pass, ground, new Mat4(new Vec3(0, -THICK / 2, 0)), camera, 1);
        }
        buildings.drawn(pass, camera);
        doors.drawn(pass, camera);
        lifts.drawn(pass, camera);
        if (pass.gathers() || lines.step() != 0) {
            return;
        }
        final List<Bounds> figures = figures();
        for (final Bounds cell : reached(figures, CellsDrawn.LARGE)) {
            cells.large(pass, camera, cell);
        }
        for (final Bounds cell : reached(figures, CellsDrawn.SMALL)) {
            cells.small(pass, camera, cell, !setting.scene()
                    .solids(new melons.innocent.core.scene.Place(cell), 0).isEmpty());
        }
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        buildings.seenThrough(pass, camera);
    }

    @Override
    public void close() {
        if (cells != null) {
            cells.close();
            cells = null;
        }
        if (lifts != null) {
            lifts.close();
            lifts = null;
        }
        if (doors != null) {
            doors.close();
            doors = null;
        }
        if (buildings != null) {
            buildings.close();
            buildings = null;
        }
        if (ground != null) {
            ground.close();
            ground = null;
        }
        if (looks != null) {
            looks.close();
            looks = null;
        }
    }
}
