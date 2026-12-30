package melons.innocent.testkit.umbrella;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.Plot;
import melons.innocent.testkit.Site;
import melons.innocent.testkit.SiteDrawn;

import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The bench on the card: whatever is stood on it, in its materials or as the engine is told of it, which is each solid
 * by its own shape, the subject grey and what is put on it amber. As the engine is told, the solids near the figure's
 * middle have the boxes they are first looked for by lit, and a light at the
 * nearest spot of each, as it answered: red where the middle is within it. At choice the spaces are shown,
 * blue-green, and how far each thing reaches with all attached to it, white. The console turns and moves
 * the subject, asks how near, puts a crate where the figure is, takes the nearest thing away, and
 * says what is attached to what. The figure, on two legs or on four, is barred and borne by all of it.
 */
public final class UmbrellaPlace implements com.example.fxsuite.vulkan.bench.Place {

    /** How many times each law is asked of a subject. */
    private static final int ASKS = 40;
    /** The most edges lit, and the most lines said of what is found and of what is attached. */
    private static final int MOST = 80;
    private static final int LINES = 12;
    private static final double METRE = 100;

    private final List<Subject> subjects;
    private final InScene setting;
    private final Engines engines;
    private final Stand stand;
    private final Dial figured;
    private final DoubleSupplier share;
    private final Dial size = new Dial("The figure's size, percent of full", 20, 100,
            Double.parseDouble(System.getProperty("umbrella.size", "100")));
    private final Dial subject;
    private final Dial turned;
    private final Dial aside;
    private final Dial raised;
    private final Dial near = new Dial("What is near the figure: within, metres", 0, 10, 1.5);
    private final Dial shown = new Dial("Shown besides the solids", List.of("nothing", "the spaces",
            "how far each thing reaches with all on it", "both"), Integer.getInteger("umbrella.shown", 1) - 1);
    private final Dial doing = new Dial("Do", List.of("put a crate where the figure is",
            "take away the thing nearest the figure", "begin again"));
    private final Dial materials = new Dial("The subject is drawn",
            List.of("in its materials", "as the engine is told"),
            Integer.getInteger("umbrella.drawn", 1) - 1);
    private final Dial ground = new Dial("The ground", Stream.concat(Stream.of("what suits it"),
            Stream.of(Site.values()).map(Site::called)).toList(), Integer.getInteger("umbrella.ground", 1) - 1);
    private SiteDrawn site;
    private Told told;
    private Dressed dressed;
    private Edges edges;
    private long done;
    private int stood;
    private List<String> problems;
    private Spot feet = new Spot(0, 0, -500);

    /**
     * {@code subjects} to choose from, one of which {@code stand} has, on {@code card}, gone about in {@code setting}
     * by one of {@code engines}, its ground going as far as {@code map}.
     */
    UmbrellaPlace(final Card card, final Laid laid, final List<Subject> subjects, final Stand stand,
                  final InScene setting, final Engines engines, final BaseMap map) {
        this(card, laid, subjects, stand, setting, engines, map, List.of("the shelled robot", "the framed robot"),
                () -> 1);
    }

    /**
     * The same, the figures that draw themselves called {@code worn}, in their order, and whichever is worn taken by
     * the engines as {@code share} says, of their full size.
     */
    UmbrellaPlace(final Card card, final Laid laid, final List<Subject> subjects, final Stand stand,
                  final InScene setting, final Engines engines, final BaseMap map, final List<String> worn,
                  final DoubleSupplier share) {
        this.setting = setting;
        this.share = share;
        this.figured = new Dial("The figure", Stream.concat(Stream.of("the bot", "the robot dog"),
                worn.stream()).toList(), Integer.getInteger("umbrella.figure", 1) - 1);
        this.engines = engines;
        this.subjects = List.copyOf(subjects);
        this.stood = this.subjects.indexOf(stand.subject());
        this.stand = stand;
        // a list is of two things at least, and one subject alone is offered beside itself
        final List<String> names = this.subjects.stream().map(Subject::name).toList();
        this.subject = new Dial("What is worked on", names.size() > 1 ? names
                : List.of(names.getFirst(), names.getFirst()), stood);
        this.turned = new Dial("Turned, degrees", 0, 360, Double.parseDouble(System.getProperty("umbrella.turned",
                "0")));
        this.aside = new Dial("Moved to its right, metres", -10, 10, 0);
        this.raised = new Dial("Raised, metres", 0, 10, 0);
        setting.become(stand.scene());
        this.problems = new Laws(stand.subject().umbrella(), ASKS).problems();
        try {
            told = new Told(card, laid);
            dressed = new Dressed(card, laid);
            edges = new Edges(card, laid);
            site = new SiteDrawn(card, laid, map);
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    @Override
    public Obstacles inTheWay() {
        // nothing is said for the old engine: what is in the way is asked of the solids themselves
        return Obstacles.NONE;
    }

    @Override
    public List<Dial> dials() {
        return List.of(subject, turned, aside, raised, near, shown, doing, figured, size, materials, ground);
    }

    @Override
    public void moving(final Motion observer) {
        feet = observer.at();
    }

    /** The figure's middle: what its solids are asked about. */
    private Spot middle() {
        return feet.plus(new Spot(0, setting.tall() / 2, 0));
    }

    /** The box round the figure. */
    private Place figure() {
        return new Place(setting.figure(feet));
    }

    @Override
    public void readied(final Camera camera) {
        final int chosen = Math.min(subject.step(), subjects.size() - 1);
        if (chosen != stood) {
            stood = chosen;
            stand.stood(subjects.get(chosen));
            final Spot before = stand.before();
            engines.sent(new Vec3(before.across(), 2, before.along()), 180);
            problems = new Laws(stand.subject().umbrella(), ASKS).problems();
        }
        stand.standing(new Frame(new Spot(aside.value() * METRE, raised.value() * METRE, 0), turned.value()));
        if (doing.asks() != done) {
            done = doing.asks();
            switch (doing.step()) {
                case 0 -> stand.put(middle());
                case 1 -> stand.taken(figure());
                default -> stand.stood(stand.subject());
            }
        }
        setting.become(stand.scene());
        // the robot dog goes by its own engine; the others go as the bot does, and draw themselves
        engines.chosen(figured.step() == 1 ? 1 : 0);
        engines.worn(Math.max(0, figured.step() - 1));
        setting.sized(size.value() / 100 * share.getAsDouble());
        told.readied(stand.scene(), clothed() ? stand.subject().worn().keySet().stream().map(Path::thing)
                .collect(Collectors.toSet()) : Set.of());
        if (clothed()) {
            dressed.readied(stand.subject(), stand.scene());
        }
        final Subject on = stand.subject();
        final Bounds round = on.umbrella().bounds();
        site.readied(ground.step() == 0 ? on.site() : Site.values()[ground.step() - 1], new Plot(round.least().across(),
                round.most().across(), round.least().along(), round.most().along()),
                on.in().orElse(round.middle().across()));
    }

    /** It is, but where a site is laid out round the subject, which has ground of its own. */
    @Override
    public boolean onTheFlat() {
        return site.ruled();
    }

    /** Whether the subject is drawn in its materials: where it has any, and that is what is chosen. */
    private boolean clothed() {
        return materials.step() == 0 && !stand.subject().worn().isEmpty();
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        if (clothed()) {
            dressed.drawn(pass, camera, true);
        }
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        final Frame stands = stand.scene().frame(new Path(stand.subject().name()));
        site.drawn(pass, new Stands(new Frame(new Spot(stands.at().across(), 0, stands.at().along()), stands.turned()))
                .matrix(), camera);
        told.drawn(pass, camera, stand.subject().name());
        if (clothed()) {
            dressed.drawn(pass, camera, false);
        }
    }

    /**
     * What is shown of it for inspection, laid over the finished picture and no part of the subject: as the engine is
     * told, the boxes the solids near the figure's middle are first looked for by and a light at the nearest spot of
     * each; at choice the spaces, and how far each thing reaches with all attached to it.
     */
    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        if (!clothed()) {
            stand.asked(middle(), near.value() * METRE).stream().limit(MOST).forEach(asked -> {
                final Vec3 colour = asked.off().far() > 0 ? new Vec3(1, 0.7, 0.1) : new Vec3(1, 0.1, 0.1);
                edges.drawn(pass, camera, stand.scene().place(asked.path()), 0.8, colour);
                edges.drawn(pass, camera, new Place(new Bounds(asked.near(), 1.5)), 3, colour);
            });
        }
        if (shown.step() % 2 == 1) {
            stand.spaces().forEach(path -> edges.drawn(pass, camera, stand.scene().place(path), 3,
                    new Vec3(0.2, 0.9, 0.8)));
        }
        if (shown.step() > 1) {
            stand.scene().things().keySet().stream().filter(name -> !name.equals(Stand.GROUND)).map(Path::new)
                    .forEach(path -> edges.drawn(pass, camera, new Place(stand.scene().full(path),
                            stand.scene().frame(path)), 1, new Vec3(0.9, 0.9, 0.9)));
        }
    }

    @Override
    public String said() {
        final String line = System.lineSeparator();
        final Place figure = figure();
        final List<Path> found = stand.scene().near(figure, near.value() * METRE);
        final List<Stand.Asked> asked = stand.asked(middle(), near.value() * METRE);
        return "Its laws: " + (problems.isEmpty() ? "it holds to all of them" : String.join("; ", problems)) + line
                + "The figure is in " + stand.scene().space(middle())
                .map(Path::toString).orElse("no space") + line
                + (asked.isEmpty() ? "No solid is as near as that to its middle"
                        : asked.stream().limit(LINES / 3).map(this::answered).collect(Collectors.joining(line))) + line
                + String.format(Locale.ENGLISH, "Within %.1f m of it, %d: ", near.value(), found.size()) + few(found)
                + line + "What is attached to what:" + line
                + String.join(line, stand.tree().stream().limit(LINES).map(told -> "  " + told).toList()) + line
                + engines.said();
    }

    private String answered(final Stand.Asked asked) {
        return String.format(Locale.ENGLISH, "%s: %.1f cm %s, out is %.2f right, %.2f up, %.2f ahead", asked.path(),
                Math.abs(asked.off().far()), asked.off().far() > 0 ? "off" : "deep", asked.off().out().across(),
                asked.off().out().up(), asked.off().out().along());
    }

    private String few(final List<Path> paths) {
        return String.join(", ", paths.stream().limit(LINES).map(Path::toString).toList())
                + (paths.size() > LINES ? " and " + (paths.size() - LINES) + " more" : "");
    }

    @Override
    public void close() {
        if (dressed != null) {
            dressed.close();
            dressed = null;
        }
        if (site != null) {
            site.close();
            site = null;
        }
        if (edges != null) {
            edges.close();
            edges = null;
        }
        if (told != null) {
            told.close();
            told = null;
        }
    }
}
