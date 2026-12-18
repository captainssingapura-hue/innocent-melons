package melons.innocent.grounds.walk;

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
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Garden;
import melons.innocent.grounds.core.GardenSize;
import melons.innocent.grounds.core.Holding;
import melons.innocent.grounds.core.Shaping;
import melons.innocent.testkit.umbrella.RoundAndRound;
import melons.innocent.testkit.umbrella.ToAndFro;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;

/**
 * A garden installed on a turntable that is mounted on a shuttle, with no card: the shuttle goes to and fro along the
 * ground, the turntable turns on it, and the garden, the very one that stands anywhere else, is set on the turntable
 * and knows nothing of either. Where it is at any moment is the scene's to work out, each from what it stands on.
 */
record Ride(Laid laid) {

    static final String SHUTTLE = "the shuttle";
    static final String TABLE = "the turntable";
    static final String GARDEN = "the garden";

    /** The shuttle's deck: how far it reaches each way, how thick it is, and how far it goes. */
    static final double DECK = 1_150;
    static final double THICK = 40;
    static final double GOES = 6_000;

    /** The turntable: how far out it reaches, how thick it is, and how many sides its round is cut in. */
    static final double ROUND = 1_000;
    static final double PLATE = 40;
    private static final int SIDES = 32;

    /** A garden of 15 m by 10 m, its soil 80 cm deep, in an enclosure, as the garden anywhere is but for its size. */
    Ride() {
        this(new Garden());
    }

    private Ride(final Garden garden) {
        this(new Laid(List.of(new Laid.Stood(garden, garden.existence(GARDEN, Map.of(garden.size(), new GardenSize(
                1_500, 1_000), garden.shaping(), new Shaping(80, 50, garden.usual().mounds()), garden.holding(),
                new Holding.Enclosed(20, 20, 30))), "installed on a turntable that is mounted on a shuttle",
                new Spot(0, 0, 0)))));
    }

    /** The garden as it was laid out. */
    Laid.Stood garden() {
        return laid.stood().getFirst();
    }

    /** The pieces of the shuttle's deck, in its own frame: its floor and a low rail each side. */
    List<Bounds> deck() {
        final List<Bounds> deck = new ArrayList<>(List.of(box(-DECK, DECK, 0, THICK, -DECK, DECK)));
        for (final int side : new int[] {-1, 1}) {
            deck.add(box(side * DECK, side * (DECK - 15), THICK, THICK + 60, -DECK, DECK));
        }
        return deck;
    }

    private Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0,
                       final double z1) {
        return new Bounds(new Spot(Math.min(x0, x1), y0, z0), new Spot(Math.max(x0, x1), y1, z1));
    }

    private Umbrella shuttle() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final List<Bounds> deck = deck();
        for (int piece = 0; piece < deck.size(); piece++) {
            parts.put("piece " + (piece + 1), new Umbrella.Fitted(new Frame(), new Plain(deck.get(piece))));
        }
        return new Jointed(Map.of("deck", new Umbrella.Fitted(new Frame(), new Made(parts))), Map.of("deck",
                new Freedom.Slides(new Spot(0, 0, 1), 0, GOES)));
    }

    private Spot rim(final int side, final double high) {
        final double round = 2 * Math.PI * side / SIDES;
        return new Spot(Math.sin(round) * ROUND, high, Math.cos(round) * ROUND);
    }

    private Umbrella table() {
        final List<List<Spot>> faces = new ArrayList<>();
        faces.add(IntStream.range(0, SIDES).mapToObj(side -> rim(side, 0)).toList());
        faces.add(IntStream.range(0, SIDES).mapToObj(side -> rim(side, PLATE)).toList());
        IntStream.range(0, SIDES).forEach(side -> faces.add(List.of(rim(side, 0), rim(side + 1, 0),
                rim(side + 1, PLATE), rim(side, PLATE))));
        final Faceted round = new Faceted(faces);
        return new Jointed(Map.of("table", new Umbrella.Fitted(new Frame(), new Made(Map.of("top",
                new Umbrella.Fitted(new Frame(), new Plain(round.bounds(), round)))))), Map.of("table",
                new Freedom.Turns(new Spot(0, 0, 0))));
    }

    /** All of it in one scene: the shuttle on the ground, the turntable on its deck, the garden on the turntable. */
    Scene scene() {
        laid.fits(laid.moves());
        final double foot = -laid.box(garden()).least().up();
        return new Scene().changes().rooted(SHUTTLE, shuttle(), new Frame())
                .set(TABLE, table(), new Path(SHUTTLE, "deck"), new Frame(new Spot(0, THICK, 0)))
                .set(GARDEN, laid.umbrella(garden()), new Path(TABLE, "table"), new Frame(new Spot(0, PLATE + foot,
                        0))).scene();
    }

    /** What moves: the shuttle to and fro, resting a while at each end, and the turntable round and round. */
    Map<String, Mover> movers() {
        return Map.of(SHUTTLE, new ToAndFro("deck", new Confined(new Carriage(2 * DECK, 40_000, 0),
                        new Drive(60_000, 300, 60), GOES + 2 * DECK, 0), List.of(0.0, GOES), 5),
                TABLE, new RoundAndRound("table", new Spun(20_000, ROUND, 300_000, 20), 8));
    }
}
