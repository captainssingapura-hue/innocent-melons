package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What an engine wants of a solid, worked out from its one answer: what is uppermost under a place and how it slopes,
 * and whether a body is in it. Both are right by hand, for a box turned and leaning and for a ramp one turn over
 * another; and they agree, since there is room on every top and none just under it.
 */
class StandingTest {

    @Test
    void whoStandsOnTheJoinOfTwoAndByRoundingInNeithersBoxIsStillOnThem() {
        final double hair = 1e-11;
        final Bounds box = new Bounds(new Spot(-100, -20, -100), new Spot(100, 0, 100));
        final Standing one = new Standing(new Path("one"), new Boxed(box), new Frame(), box);
        for (final Spot over : List.of(new Spot(100 + hair, 0, 7), new Spot(-100 - hair, 0, 7), new Spot(7, 0, 100
                + hair), new Spot(7, 0, -100 - hair))) {
            assertEquals(0, one.top(over.across(), over.along(), 50, 100).orElseThrow().high(), 0.01);
        }
    }

    private final Random chance = new Random(17);
    private final Spiral ramp = new Spiral(540, 860, 25, 350, 2.25);

    private Standing box(final double wide, final double high, final double deep, final Frame frame) {
        final Bounds bounds = new Bounds(new Spot(-wide / 2, 0, -deep / 2), new Spot(wide / 2, high, deep / 2));
        return new Standing(new Path("a box"), new Boxed(bounds), bounds, frame);
    }

    private Bounds body(final Spot feet, final double wide, final double tall) {
        return new Bounds(feet.minus(new Spot(wide / 2, 0, wide / 2)), feet.plus(new Spot(wide / 2, tall, wide / 2)));
    }

    @Test
    void theTopOfATurnedWallIsOverTheWallAndNotOverTheBoxRoundIt() {
        final Standing wall = box(400, 250, 10, new Frame(new Spot(0, 0, 0), 30));
        final Spot on = wall.frame().outward(new Spot(150, 0, 3));
        final Standing.Top top = wall.top(on.across(), on.along(), 400, 400).orElseThrow();
        assertEquals(250, top.high(), 1e-6);
        assertEquals(1, top.faces().up(), 1e-6);
        final Spot beside = wall.frame().outward(new Spot(150, 0, 8));
        assertEquals(Optional.empty(), wall.top(beside.across(), beside.along(), 400, 400));
        // asked from within it, nothing of it is under there but the ground it stands on
        assertEquals(Optional.empty(), wall.top(on.across(), on.along(), 100, 100));
        assertEquals(250, wall.top(on.across(), on.along(), 250, 10).orElseThrow().high(), 1e-6);
    }

    @Test
    void theTopOfALeaningSlabSlopesAsItLeans() {
        final Frame leaning = new Frame(new Spot(0, 100, 0), new Turn(new Spot(1, 0, 0),
                Math.toRadians(-20)));
        final Standing slab = box(300, 10, 300, leaning);
        final double at = slab.top(0, 0, 500, 500).orElseThrow().high();
        final Standing.Top on = slab.top(0, 100, 500, 500).orElseThrow();
        assertEquals(Math.tan(Math.toRadians(20)) * 100, on.high() - at, 1e-3);
        assertEquals(Math.cos(Math.toRadians(20)), on.faces().up(), 1e-6);
    }

    @Test
    void eachTurnOfTheRampIsFoundUnderWhereItIsAskedFrom() {
        final Standing standing = new Standing(new Path("the ramp"), ramp, ramp.bounds(),
                new Frame(new Spot(40, 60, -10), 25));
        for (double turn = 0.05; turn < 1.2; turn += 0.07) {
            final double round = turn * 2 * Math.PI;
            final Spot spot = standing.frame().outward(new Spot(Math.sin(round) * 700, 0, Math.cos(round) * 700));
            final double low = 60 + ramp.top(round);
            assertEquals(low, standing.top(spot.across(), spot.along(), low + 200, 400).orElseThrow().high(), 1e-3);
            assertEquals(low + 350, standing.top(spot.across(), spot.along(), low + 600, 900).orElseThrow().high(),
                    1e-3);
            // from within the turn over it, it is the turn beneath that is under there
            assertEquals(low, standing.top(spot.across(), spot.along(), low + 340, 900).orElseThrow().high(), 1e-3);
        }
    }

    @Test
    void aBodyIsInATurnedWallWhereItIsAndNotInTheBoxRoundIt() {
        final Standing wall = box(400, 250, 10, new Frame(new Spot(0, 0, 0), 30));
        final Spot ahead = wall.frame().outward(new Spot(0, 0, 5 + 32));
        final Spot off = wall.frame().turned().turned(new Spot(0, 0, 1));
        assertFalse(wall.meets(body(ahead.plus(off.times(0.1)), 64, 188)));
        assertTrue(wall.meets(body(ahead.minus(off.times(0.1)), 64, 188)));
        // a rail no thicker than a finger is met wherever it crosses the body, and what lies low may be let by
        for (double high = 8; high < 180; high += 7) {
            final Standing rail = box(300, 1.5, 1.5, new Frame(new Spot(0, high, 12), 40));
            assertTrue(rail.meets(body(new Spot(0, 0, 0), 64, 188)), "at " + high);
            final double from = high;
            assertFalse(rail.meets(body(new Spot(0, 0, 0), 64, 188), spot -> spot.up() > from + 2));
        }
    }

    @Test
    void aLineIsStoppedWhereItComesToAThingAndGoesByBesideIt() {
        final Standing wall = box(400, 250, 1, new Frame(new Spot(0, 0, 100), 30));
        final Spot from = new Spot(0, 100, 0);
        final double square = Math.cos(Math.toRadians(30));
        assertEquals((100 * square - 0.5 - 12) / square / 300, wall.clear(from, new Spot(0, 100, 300), 12), 1e-3);
        assertEquals(1, wall.clear(from, new Spot(0, 400, 0), 12));
        assertEquals(1, wall.clear(from.plus(new Spot(0, 170, 0)), new Spot(0, 270, 300), 12), "over it");
    }

    /** What bears a body does not hold it out, and a little lower there is no room: the two are one answer. */
    @Test
    void thereIsRoomOnEveryTopAndNoneJustUnderIt() {
        int tops = 0;
        for (int ask = 0; ask < 4_000; ask++) {
            final Frame frame = new Frame(new Spot(0, 0, 0), new Turn(
                    new Spot(chance.nextDouble() - 0.5, 1, chance.nextDouble() - 0.5), chance.nextDouble() * 6));
            final Standing solid = ask % 2 == 0 ? box(200, 60, 300, frame)
                    : new Standing(new Path("the ramp"), ramp, ramp.bounds(), frame);
            final double size = ask % 2 == 0 ? 300 : 1_700;
            final double across = (chance.nextDouble() - 0.5) * size;
            final double along = (chance.nextDouble() - 0.5) * size;
            final Optional<Standing.Top> top = solid.top(across, along, 2_000, 4_000);
            if (top.isPresent()) {
                tops++;
                final Spot on = new Spot(across, top.get().high(), along);
                assertEquals(0, solid.off(on).far(), 0.04, ask + ": " + on);
                assertTrue(solid.off(on.plus(new Spot(0, 0.5, 0))).far() > 0, ask + ": " + on);
                assertTrue(solid.off(on.minus(new Spot(0, 0.1, 0))).far() < 0, ask + ": " + on);
            }
        }
        assertTrue(tops > 800, "tops found: " + tops);
    }

    /** Two boards side by side: wherever one comes down on them, on the join too, one of them tells its top. */
    @Test
    void nobodyFallsThroughTheJoinOfTwoBoards() {
        final Scene scene = new Scene().changes()
                .rooted("left", new Plain(new Bounds(new Spot(-100, 0, 0), new Spot(0, 10, 100))), new Frame())
                .rooted("right", new Plain(new Bounds(new Spot(0, 0, 0), new Spot(100, 10, 100))), new Frame()).scene();
        for (double aside = -0.05; aside <= 0.05; aside += 0.0005) {
            final double across = Math.abs(aside) < 0.0004 ? 0 : aside;
            final double high = java.util.stream.Stream.of("left", "right").map(name -> scene.standing(new Path(name))
                    .top(across, 50, 63.3, 100)).flatMap(java.util.Optional::stream).mapToDouble(Standing.Top::high)
                    .max().orElseThrow();
            assertEquals(10, high, 1e-3, "at " + across);
        }
    }
}
