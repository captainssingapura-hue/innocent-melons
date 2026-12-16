package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * What an umbrella object must hold to, put to some that do and to some made wrong on purpose, each in one way: its
 * bounds too small for a part of it, and a part it does not name where it is.
 */
class LawsTest {

    private final Umbrella brick = new Plain(new Bounds(new Spot(0, 0, 0), 10));

    private Umbrella row(final int count) {
        final Map<String, Umbrella.Fitted> parts = new HashMap<>();
        for (int part = 0; part < count; part++) {
            parts.put("brick " + part, new Umbrella.Fitted(new Frame(new Spot(part * 25, 0, part % 3 * 5), part * 7),
                    brick));
        }
        return new Made(parts);
    }

    /** {@code right}, but for its bounds and for a part it keeps to itself. */
    private record Wrong(Umbrella right, Bounds bounds, String kept) implements Umbrella {

        @Override
        public Optional<Leaf<?>> space() {
            return right.space();
        }

        @Override
        public Optional<Form> form() {
            return right.form();
        }

        @Override
        public List<String> parts(final Bounds where) {
            return right.parts(where).stream()
                    .filter(name -> !name.equals(kept) || where.equals(bounds)).toList();
        }

        @Override
        public Fitted part(final String name) {
            return right.part(name);
        }
    }

    @Test
    void whatIsMadeRightHasNothingWrong() {
        assertEquals(List.of(), new Laws(brick, 60).problems());
        assertEquals(List.of(), new Laws(row(5), 60).problems());
        assertEquals(List.of(), new Laws(row(60), 60).problems());
        assertEquals(List.of(), new Laws(new Made(Map.of("a row", new Umbrella.Fitted(new Frame(new Spot(0, 50, 0),
                20), row(30)), "another", new Umbrella.Fitted(new Frame(), row(3)))), 60).problems());
    }

    @Test
    void whatIsMadeWrongIsToldOf() {
        final Umbrella row = row(5);
        final Bounds small = new Bounds(row.bounds().least(), row.bounds().most().minus(new Spot(3, 0, 0)));
        assertFalse(new Laws(new Wrong(row, small, ""), 60).problems().isEmpty());
        assertEquals(List.of("it / brick 2 is not named where it is"),
                new Laws(new Wrong(row, row.bounds(), "brick 2"), 60).problems());
    }

    @Test
    void everyShapeThereIsHoldsToTheLaws() {
        final Ball ball = new Ball(new Spot(20, 0, 5), 35);
        final Spiral ramp = new Spiral(540, 860, 25, 350, 2.25);
        final Umbrella round = new Plain(ball.bounds(), ball);
        assertEquals(List.of(), new Laws(round, 400).problems());
        assertEquals(List.of(), new Laws(new Plain(ramp.bounds(), ramp), 400).problems());
        assertEquals(List.of(), new Laws(new Made(Map.of("a ball", new Umbrella.Fitted(new Frame(
                new Spot(0, 60, 0), 40), round), "a row", new Umbrella.Fitted(new Frame(), row(30)))), 400).problems());
    }

    @Test
    void aShapeThatIsWrongIsToldOf() {
        final Boxed box = new Boxed(brick.bounds());
        final Form tooFar = spot -> new Form.Off(box.off(spot).far() * 1.2, box.off(spot).out());
        final Form wrongWay = spot -> new Form.Off(box.off(spot).far(), box.off(spot).out().times(-1));
        final Form tooBig = new Ball(new Spot(0, 0, 0), 14);
        for (final Form wrong : List.of(tooFar, wrongWay, tooBig)) {
            assertEquals(1, new Laws(new Plain(brick.bounds(), wrong), 400).problems().size());
        }
    }
}
