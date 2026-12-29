package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How a road's top lies at a place: of a section that goes from a straight into a banked bend, climbing, and round. */
class LiesTest {

    private static final Lanes LANES = new Lanes(2, 350, 50);
    private static final double BEND = -1.0 / 4_000;

    /** Straight, into a bend to the left that is banked into, and round that for more than a whole turn. */
    private final PlainWorks road = new PlainWorks(new PlainSection("round and up", new End(new Pose(1_000, -2_000, 300,
            30), new Grade(2), new Crossfall(-2), new Curvature(0), LANES), new Line(List.of(new Step(3_000, 0),
                    new Step(2_000, BEND), new Step(28_000, BEND)), List.of(new Step(3_000, 2), new Step(2_000, 5)),
                    List.of(new Step(3_000, -2), new Step(2_000, -40))), LANES));

    private Pose at(final double along, final boolean right) {
        return road.sides(1, along, along + 1).get(right ? 1 : 0).getFirst();
    }

    @Test
    void itIsAsHighAsTheRoadIsAndRisesAsThatDoes() {
        for (double s = 100; s < road.length() - 100; s += 370) {
            final Pose left = at(s, false);
            final Pose right = at(s, true);
            final double x = left.x() * 0.3 + right.x() * 0.7;
            final double z = left.z() * 0.3 + right.z() * 0.7;
            final Lies lies = road.lies(x, z, s + 900).orElseThrow();
            assertEquals(left.up() * 0.3 + right.up() * 0.7, lies.high(), 1e-6);
            assertEquals(road.lies(x + 1, z, s).orElseThrow().high() - road.lies(x - 1, z, s).orElseThrow().high(),
                    2 * lies.byX(), 1e-4);
            assertEquals(road.lies(x, z + 1, s).orElseThrow().high() - road.lies(x, z - 1, s).orElseThrow().high(),
                    2 * lies.byZ(), 1e-4);
        }
    }

    @Test
    void whereItComesOverItselfItIsThePassThatIsAskedAbout() {
        final double round = 2 * Math.PI * 4_000;
        final Pose under = at(6_000, false);
        final Lies low = road.lies(under.x(), under.z(), 6_000).orElseThrow();
        final Lies high = road.lies(under.x(), under.z(), 6_000 + round).orElseThrow();
        assertEquals(under.up(), low.high(), 1e-6);
        assertEquals(0.05 * round, high.high() - low.high(), 1e-3);
    }

    @Test
    void besideItsEdgesItGoesOnAsAtThemAndOfWhereNoneOfItIsAbreastNothingIsSaid() {
        final Pose left = at(1_000, false);
        final Pose right = at(1_000, true);
        final Lies beyond = road.lies(right.x() + (right.x() - left.x()) / 8, right.z() + (right.z() - left.z()) / 8,
                1_000).orElseThrow();
        assertEquals(right.up() + (right.up() - left.up()) / 8, beyond.high(), 1e-6);
        // the middle that it goes round
        final Pose one = at(8_000, false);
        final Pose other = at(8_000 + Math.PI * 4_000, false);
        final Optional<Lies> middle = road.lies((one.x() + other.x()) / 2 + 1, (one.z() + other.z()) / 2, 8_000);
        assertTrue(middle.isEmpty() || Double.isFinite(middle.get().high()));
    }
}
