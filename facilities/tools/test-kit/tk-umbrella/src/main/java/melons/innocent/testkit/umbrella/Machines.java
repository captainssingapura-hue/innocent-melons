package melons.innocent.testkit.umbrella;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.mechanism.Carriage;
import melons.innocent.core.mechanism.Confined;
import melons.innocent.core.mechanism.Drive;
import melons.innocent.core.mechanism.Spun;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Freedom;
import melons.innocent.core.moving.Jointed;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.testkit.Site;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.IntStream;

/**
 * Things that move of themselves, none of them anything that is built anywhere: to try what rides by. A deck that rises
 * beside a ledge; a cabin with walls and a roof that stops at three floors; a shuttle on the level that goes fast; a
 * table that turns, with a post on it to be walked into; and that table on the shuttle, the one carried by the other.
 */
public record Machines() {

    private static final double THICK = 20;
    /** How far apart what moves and what stands beside it are. */
    private static final double GAP = 3;
    /** The cabin's floor is so wide and deep, so high inside, and its floors so far apart. */
    private static final double WIDE = 260;
    private static final double DEEP = 210;
    private static final double HIGH = 260;
    private static final double STOREY = 500;
    /** The shuttle's deck, and how far it goes. */
    private static final double LONG = 1_000;
    private static final double GOES = 5_000;
    private static final double TABLE = 180;
    private static final int SIDES = 16;

    /** All of them. */
    public List<Subject> all() {
        return List.of(deck(), cabin(), shuttle(List.of(), Map.of(), "the shuttle"),
                new Subject("the turntable", table(), List.of(), Map.of(), OptionalDouble.empty(), Site.CITY,
                        Map.of("the turntable", turning())),
                shuttle(List.of(new Subject.Put("the turntable", table(), new Path("the loaded shuttle", "deck"),
                        new Frame(new Spot(-200, THICK, 0)))), Map.of("the turntable", turning()),
                        "the loaded shuttle"));
    }

    private Umbrella.Fitted box(final double left, final double right, final double low, final double high,
                                final double back, final double front) {
        return new Umbrella.Fitted(new Frame(), new Plain(new Bounds(new Spot(left, low, back),
                new Spot(right, high, front))));
    }

    /** A deck 3 m square that rises 4 m to a ledge behind it, and comes down again. */
    private Subject deck() {
        final Confined engine = new Confined(new Carriage(THICK, 400, 0), new Drive(9_000, 150, 100), 400 + THICK, 1);
        return new Subject("the rising deck", new Jointed(Map.of("deck", box(-150, 150, 0, THICK, -150, 150),
                "ledge", box(-300, 300, 400, 400 + THICK, -450, -150 - GAP),
                "pier", box(-300, 300, 0, 400, -450, -250)),
                Map.of("deck", new Freedom.Slides(new Spot(0, 1, 0), 0, engine.most()))), List.of(), Map.of(),
                OptionalDouble.empty(), Site.CITY, Map.of("the rising deck",
                new ToAndFro("deck", engine, List.of(0.0, 400.0), 4)));
    }

    /** A cabin open in front that stops at three floors, each before it, the ground the lowest. */
    private Subject cabin() {
        final double a = WIDE / 2;
        final double l = DEEP / 2;
        final Umbrella cabin = new Made(Map.of("floor", box(-a, a, 0, 10, -l, l), "back", box(-a, a, 10, HIGH, -l,
                -l + 5), "left", box(-a, -a + 5, 10, HIGH, -l + 5, l), "right", box(a - 5, a, 10, HIGH, -l + 5, l),
                "roof", box(-a, a, HIGH, HIGH + 10, -l, l)));
        final Confined engine = new Confined(new Carriage(HIGH + 10, 900, 1_300), new Drive(8_000, 250, 110),
                2 * STOREY + HIGH + 10, 1);
        final double front = l + GAP;
        return new Subject("the cabin", new Jointed(Map.of("cabin", new Umbrella.Fitted(new Frame(), cabin),
                "first floor", box(-300, 300, STOREY - 10, STOREY + 10, front, front + 400),
                "second floor", box(-300, 300, 2 * STOREY - 10, 2 * STOREY + 10, front, front + 400),
                "left post", box(-300, -280, 0, 2 * STOREY - 10, front + 380, front + 400),
                "right post", box(280, 300, 0, 2 * STOREY - 10, front + 380, front + 400)),
                Map.of("cabin", new Freedom.Slides(new Spot(0, 1, 0), 0, engine.most()))), List.of(), Map.of(),
                OptionalDouble.empty(), Site.CITY, Map.of("the cabin", new ToAndFro("cabin", engine,
                List.of(0.0, STOREY, 2 * STOREY), 5)));
    }

    /** A deck with a rail along each side that goes 50 m to the left and back, at up to 8 m a second. */
    private Subject shuttle(final List<Subject.Put> put, final Map<String, Mover> more,
                            final String name) {
        final Umbrella deck = new Made(Map.of("floor", box(-LONG / 2, LONG / 2, 0, THICK, -200, 200),
                "far rail", box(-LONG / 2, LONG / 2, THICK, 110, -200, -190),
                "left rail", box(-LONG / 2, -LONG / 2 + 10, THICK, 110, -190, 200),
                "right rail", box(LONG / 2 - 10, LONG / 2, THICK, 110, -190, 200)));
        final Confined engine = new Confined(new Carriage(LONG, 6_000, 0), new Drive(20_000, 800, 130), GOES + LONG,
                0);
        final Map<String, Mover> movers = new HashMap<>(more);
        movers.put(name, new ToAndFro("deck", engine, List.of(0.0, GOES), 6));
        return new Subject(name, new Jointed(Map.of("deck", new Umbrella.Fitted(new Frame(), deck)),
                Map.of("deck", new Freedom.Slides(new Spot(-1, 0, 0), 0, engine.most()))), put, Map.of(),
                OptionalDouble.of(0), Site.CITY, movers);
    }

    /** A round table to stand on, with a post on it halfway out. */
    private Umbrella table() {
        final List<List<Spot>> faces = new ArrayList<>();
        faces.add(IntStream.range(0, SIDES).mapToObj(side -> rim(side, 0)).toList());
        faces.add(IntStream.range(0, SIDES).mapToObj(side -> rim(side, THICK)).toList());
        IntStream.range(0, SIDES).forEach(side -> faces.add(List.of(rim(side, 0), rim(side + 1, 0),
                rim(side + 1, THICK), rim(side, THICK))));
        final Faceted round = new Faceted(faces);
        return new Jointed(Map.of("table", new Umbrella.Fitted(new Frame(), new Made(Map.of(
                "top", new Umbrella.Fitted(new Frame(), new Plain(round.bounds(), round)),
                "post", box(-10, 10, THICK, 130, -120, -100))))),
                Map.of("table", new Freedom.Turns(new Spot(0, 0, 0))));
    }

    private Spot rim(final int side, final double high) {
        final double round = 2 * Math.PI * side / SIDES;
        return new Spot(Math.sin(round) * TABLE, high, Math.cos(round) * TABLE);
    }

    private RoundAndRound turning() {
        return new RoundAndRound("table", new Spun(500, TABLE, 900, 40), 30);
    }
}
