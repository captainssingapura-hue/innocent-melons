package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The state store: a flap on a hinge, in a house of two, opened and shut. Every query goes by how it stands, what is on
 * it goes with it, the other flap and the scene before are as they were, and a thing that is as designed has no state.
 */
class StatesTest {

    /** How far a flap is turned up, in degrees. */
    private record Turned(double degrees) implements State {
    }

    /** A board a metre long and 10 cm thick, hinged at one end: flat at nothing, and upright at 90. */
    private record Flap(double degrees, Umbrella board, Bounds bounds) implements Umbrella {

        Flap() {
            this(0, new Plain(new Bounds(new Spot(0, 0, 0), new Spot(100, 10, 50))),
                    new Bounds(new Spot(-11, -1, 0), new Spot(102, 102, 50)));
        }

        @Override
        public Optional<Leaf<?>> space() {
            return Optional.empty();
        }

        @Override
        public Optional<Form> form() {
            return Optional.empty();
        }

        @Override
        public Umbrella as(final State state) {
            return state instanceof Turned(double to) ? new Flap(to, board, bounds) : this;
        }

        @Override
        public List<String> parts(final Bounds where) {
            return bounds.overlaps(where) ? List.of("board") : List.of();
        }

        @Override
        public Fitted part(final String name) {
            return new Fitted(new Frame(new Spot(0, 0, 0), new melons.innocent.core.motion.Turn(new Spot(0, 0, 1),
                    Math.toRadians(degrees))), board);
        }
    }

    private final Path flap = new Path("the house", "hall", "flap");
    private final Path board = flap.down("board");
    private final Scene shut = new Scene().changes().rooted("the house", new Made(Map.of("hall",
            new Umbrella.Fitted(new Frame(new Spot(500, 0, 0)), new Made(Map.of("flap", new Umbrella.Fitted(
                    new Frame(), new Flap()), "other flap", new Umbrella.Fitted(new Frame(new Spot(0, 0, 300)),
                    new Flap())))))), new Frame()).scene();

    private Scene turned(final Scene scene, final double degrees) {
        return scene.changes().state(flap, Optional.of(new Turned(degrees))).scene();
    }

    @Test
    void everyQueryGoesByHowItStands() {
        final Scene open = turned(shut, 90);
        final double up = Math.signum(open.frame(board).outward(new Spot(100, 0, 25)).up());
        assertEquals(1, up, "turned up and not down");
        final Spot flat = new Spot(580, 5, 25);
        final Spot high = new Spot(495, 80, 25);
        assertTrue(shut.off(board, flat).far() < 0 && shut.off(board, high).far() > 60);
        assertTrue(open.off(board, flat).far() > 60 && open.off(board, high).far() < 0);
        assertTrue(shut.near(new Place(flat), 0).contains(board) && !shut.near(new Place(high), 0).contains(board));
        assertTrue(open.near(new Place(high), 0).contains(board) && !open.near(new Place(flat), 0).contains(board));
        assertTrue(open.solids(new Place(high), 0).contains(board));
        assertEquals(new Turned(90), open.state(flap).orElseThrow());
        assertEquals(List.of(flap), open.stated());
    }

    @Test
    void onlyWhatDiffersIsKept() {
        final Scene open = turned(shut, 40);
        assertTrue(shut.stated().isEmpty() && shut.states("the house").none(), "the scene before is as it was");
        final Scene both = open.changes().state(new Path("the house", "hall", "other flap"),
                Optional.of(new Turned(10))).scene();
        assertSame(open.states("the house").down("hall").down("flap"),
                both.states("the house").down("hall").down("flap"), "what has not changed is shared");
        final Scene again = open.changes().state(flap, Optional.empty()).scene();
        assertTrue(again.states("the house").none() && again.states("the house").parts().isEmpty());
        assertEquals(shut.frame(board), again.frame(board));
        assertFalse(open.changes().gone("the house").rooted("the house", shut.thing("the house").umbrella(),
                new Frame()).scene().states("the house").down("hall").own().isPresent(), "gone with its thing");
        assertTrue(open.changes().gone("the house").scene().stated().isEmpty());
    }

    @Test
    void whatIsOnAPartGoesWithIt() {
        final Scene with = shut.changes().set("the cup", new Plain(new Bounds(new Spot(0, 5, 0), 5)), board,
                new Frame(new Spot(90, 10, 25))).scene();
        final Scene open = turned(with, 90);
        final Spot cup = open.place(new Path("the cup")).middle();
        assertTrue(cup.up() > 85 && cup.across() < 500, "up, on the far side of the board: " + cup);
        assertEquals(List.of(new Path("the cup")), open.near(new Place(cup), 0).stream()
                .filter(path -> path.thing().equals("the cup")).toList());
        assertTrue(open.full(new Path("the house")).most().up() >= cup.up());
    }

    @Test
    void inEveryStateItHoldsToTheLawsAndToItsBounds() {
        for (int degrees = 0; degrees <= 90; degrees += 15) {
            assertEquals(List.of(), new Laws(new Flap().as(new Turned(degrees)), 20).problems());
        }
        final Umbrella grows = new Umbrella() {
            @Override
            public Bounds bounds() {
                return new Bounds(new Spot(0, 0, 0), 1);
            }

            @Override
            public Optional<Leaf<?>> space() {
                return Optional.empty();
            }

            @Override
            public Optional<Form> form() {
                return Optional.empty();
            }

            @Override
            public Umbrella as(final State state) {
                return new Plain(new Bounds(new Spot(0, 0, 0), 2));
            }

            @Override
            public List<String> parts(final Bounds where) {
                return List.of();
            }

            @Override
            public Fitted part(final String name) {
                throw new IllegalArgumentException(name);
            }
        };
        final Scene scene = new Scene().changes().rooted("it", grows, new Frame()).scene();
        assertThrows(IllegalArgumentException.class,
                () -> scene.changes().state(new Path("it"), Optional.of(new Turned(1))));
        assertThrows(java.util.NoSuchElementException.class,
                () -> scene.changes().state(new Path("nobody"), Optional.of(new Turned(1))));
    }
}
