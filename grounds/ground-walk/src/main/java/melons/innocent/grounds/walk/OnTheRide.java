package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.mechanism.Carriage;
import melons.innocent.core.mechanism.Confined;
import melons.innocent.core.mechanism.Drive;
import melons.innocent.core.mechanism.Spun;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Freedom;
import melons.innocent.core.moving.Jointed;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.testkit.umbrella.RoundAndRound;
import melons.innocent.testkit.umbrella.ToAndFro;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;

/**
 * The base test for whatever is built to stand still, with no card: a shuttle that goes to and fro along the ground, a
 * turntable that turns on its deck, and whatever is tried seated on the turntable, knowing nothing of either. The table
 * reaches so far out as it is told, enough for what is on it and room to stand round it; the deck a little further.
 * Where anything is at any moment is the scene's to work out, each from what it stands on; and what is drawn of it is
 * drawn where the scene's frame puts it.
 *
 * @param round   how far out the turntable reaches, in centimetres
 * @param seating what sets the subject on the table
 * @param shown   what is drawn, each where the scene has the thing or part at its path
 * @param said    what the subject is, in words
 */
public record OnTheRide(double round, Seating seating, List<Shown> shown, String said) {

    static final String SHUTTLE = "the shuttle";
    static final String TABLE = "the turntable";

    /** How thick the deck and the table are, how far the deck goes, and how much further than the table it reaches. */
    static final double THICK = 40;
    static final double PLATE = 40;
    static final double GOES = 6_000;
    private static final double BEYOND = 150;
    private static final int SIDES = 32;

    public OnTheRide {
        shown = List.copyOf(shown);
    }

    /** What sets whatever is tried on the turntable, and whatever stands in or on that. */
    public interface Seating {

        /** {@code changes} with the subject set on what is at {@code table}, whose top is {@code top} up its frame. */
        Changes seated(Changes changes, Path table, double top);
    }

    /** What is drawn of the subject: the faces of what is at {@code path}, in its own frame. */
    public record Shown(Path path, Faces faces) {
    }

    /** Where the turntable's top is, to set things on. */
    public Path table() {
        return new Path(TABLE, "table");
    }

    /** Where the shuttle's deck is, which the turntable is set on. */
    public Path shuttle() {
        return new Path(SHUTTLE, "deck");
    }

    /** How high over the ground the turntable's top is, as the ride is set. */
    public double top() {
        return THICK + PLATE;
    }

    /** How far the shuttle's deck reaches each way from its middle. */
    double deckReach() {
        return round + BEYOND;
    }

    /** The pieces of the shuttle's deck, in its own frame: its floor and a low rail each side. */
    List<Bounds> deck() {
        final double reach = deckReach();
        final List<Bounds> deck = new ArrayList<>(List.of(box(-reach, reach, 0, THICK, -reach, reach)));
        for (final int side : new int[] {-1, 1}) {
            deck.add(box(side * reach, side * (reach - 15), THICK, THICK + 60, -reach, reach));
        }
        return deck;
    }

    private Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0,
                       final double z1) {
        return new Bounds(new Spot(Math.min(x0, x1), y0, z0), new Spot(Math.max(x0, x1), y1, z1));
    }

    private Umbrella carriage() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final List<Bounds> deck = deck();
        for (int piece = 0; piece < deck.size(); piece++) {
            parts.put("piece " + (piece + 1), new Umbrella.Fitted(new Frame(), new Plain(deck.get(piece))));
        }
        return new Jointed(Map.of("deck", new Umbrella.Fitted(new Frame(), new Made(parts))), Map.of("deck",
                new Freedom.Slides(new Spot(0, 0, 1), 0, GOES)));
    }

    private Spot rim(final int side, final double high) {
        final double turned = 2 * Math.PI * side / SIDES;
        return new Spot(Math.sin(turned) * round, high, Math.cos(turned) * round);
    }

    private Umbrella turntable() {
        final List<List<Spot>> faces = new ArrayList<>();
        faces.add(IntStream.range(0, SIDES).mapToObj(side -> rim(side, 0)).toList());
        faces.add(IntStream.range(0, SIDES).mapToObj(side -> rim(side, PLATE)).toList());
        IntStream.range(0, SIDES).forEach(side -> faces.add(List.of(rim(side, 0), rim(side + 1, 0),
                rim(side + 1, PLATE), rim(side, PLATE))));
        final Faceted plate = new Faceted(faces);
        return new Jointed(Map.of("table", new Umbrella.Fitted(new Frame(), new Made(Map.of("top",
                new Umbrella.Fitted(new Frame(), new Plain(plate.bounds(), plate)))))), Map.of("table",
                new Freedom.Turns(new Spot(0, 0, 0))));
    }

    /** All of it in one scene: the shuttle on the ground, the turntable on its deck, the subject on the turntable. */
    public Scene scene() {
        return seating.seated(new Scene().changes().rooted(SHUTTLE, carriage(), new Frame())
                .set(TABLE, turntable(), new Path(SHUTTLE, "deck"), new Frame(new Spot(0, THICK, 0))), table(),
                PLATE).scene();
    }

    /** What moves: the shuttle to and fro, resting a while at each end, and the turntable round and round. */
    public Map<String, Mover> movers() {
        final double reach = deckReach();
        return Map.of(SHUTTLE, new ToAndFro("deck", new Confined(new Carriage(2 * reach, 40_000, 0),
                        new Drive(60_000, 300, 60), GOES + 2 * reach, 0), List.of(0.0, GOES), 5),
                TABLE, new RoundAndRound("table", new Spun(20_000, round, 300_000, 20), 8));
    }

    /** Where what is at {@code path} is drawn in {@code scene}: the matrix that takes its own frame to the world's. */
    public Mat4 drawn(final Scene scene, final Path path) {
        return new Standing(scene.frame(path)).matrix();
    }
}
