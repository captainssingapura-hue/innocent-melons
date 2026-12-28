package melons.innocent.core.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxed;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import org.junit.jupiter.api.Test;

/** A car's body going about among what stands still: walls, posts, a hollow building, and the road under it. */
class StandingInTheWayTest {

    private static final double TICK = 1.0 / 120;
    /** Two metres wide, five long, its lower body 25 cm off the road and its cabin on that. */
    private final Body car = new Body(List.of(new Bounds(new Spot(-100, 25, -250), new Spot(100, 95, 250)), new Bounds(
            new Spot(-85, 95, -200), new Spot(85, 150, 80))));
    private final Colliding colliding = new Colliding();

    private Umbrella box(final double wide, final double high, final double deep) {
        return new Plain(new Bounds(new Spot(-wide / 2, 0, -deep / 2), new Spot(wide / 2, high, deep / 2)));
    }

    private Scene with(final String name, final Umbrella thing, final Frame stands) {
        return new Scene().changes().rooted(name, thing, stands).scene();
    }

    /** A tick of the car from {@code from}, {@code heading} degrees round, going {@code speed} centimetres a second. */
    private Settled tick(final Scene scene, final Spot from, final double heading, final double speed) {
        return tick(scene, from, heading, heading, speed);
    }

    /** The same, going {@code toward} so many degrees round, whichever way it heads. */
    private Settled tick(final Scene scene, final Spot from, final double heading, final double toward,
                         final double speed) {
        final double round = Math.toRadians(toward);
        final Spot to = from.plus(new Spot(Math.sin(round), 0, Math.cos(round)).times(speed * TICK));
        return colliding.settled(scene, new Nearby(any -> true), new Mover(car, new Way(new Frame(from, heading),
                new Frame(to, heading)), TICK));
    }

    @Test
    void withNothingInItsWayItGoesAllOfIt() {
        final Settled settled = tick(with("a wall", box(1_000, 300, 20), new Frame(new Spot(0, 0, 400))), new Spot(0, 0,
                0), 0, 5_000);
        assertEquals(List.of(), settled.met());
        assertEquals(5_000 * TICK, settled.at().at().along(), 1e-9);
        assertEquals(5_000, settled.goes().along(), 1e-6);
    }

    @Test
    void squareAtAWallItStopsAtItsFace() {
        final Settled settled = tick(with("a wall", box(1_000, 300, 20), new Frame(new Spot(0, 0, 280))), new Spot(0, 0,
                0), 0, 5_000);
        assertEquals("a wall", settled.met().getFirst().what().thing());
        assertEquals(20, settled.at().at().along(), 1);
        assertTrue(settled.at().at().along() < 20, "not in it");
        assertEquals(0, settled.goes().length(), 1);
    }

    @Test
    void noSpeedTakesItThroughAThinPost() {
        for (final double speed : new double[] {500, 3_000, 9_000, 40_000}) {
            Spot at = new Spot(0, 0, 0);
            final Scene scene = with("a post", box(4, 300, 4), new Frame(new Spot(93, 0, 600), 30));
            for (int step = 0; step < 200 && at.along() < 2_000; step++) {
                final Settled settled = tick(scene, at, 0, speed);
                at = settled.at().at();
                if (!settled.met().isEmpty()) {
                    break;
                }
            }
            assertTrue(at.along() > 340 && at.along() < 348, "stopped at the post at " + speed + ": " + at);
        }
    }

    @Test
    void glancingAlongAWallItGoesOnAlongItAndIsTurnedAway() {
        final Scene scene = with("a wall", box(20, 300, 100_000), new Frame(new Spot(160, 0, 0)));
        final Settled settled = tick(scene, new Spot(0, 0, 0), 15, 3_000);
        assertFalse(settled.met().isEmpty());
        assertTrue(settled.at().at().along() > 0.8 * 3_000 * TICK, "along the wall still: " + settled.at());
        assertTrue(settled.goes().along() > 2_500, "most of its going kept: " + settled.goes());
        assertTrue(settled.turning() < 0, "turned to the left, away from it: " + settled.turning());
    }

    @Test
    void upAgainstAWallItGoesAlongItAndAwayFromIt() {
        final Scene scene = with("a wall", box(20, 300, 100_000), new Frame(new Spot(110.4, 0, 0)));
        for (final double toward : new double[] {0, -20, -90, 180}) {
            assertEquals(List.of(), tick(scene, new Spot(0, 0, 0), 0, toward, 2_000).met(), "toward " + toward);
        }
        assertFalse(tick(scene, new Spot(0, 0, 0), 0, 20, 2_000).met().isEmpty(), "and not into it");
    }

    @Test
    void aHollowBuildingIsDrivenThroughBetweenItsWalls() {
        final Map<String, Umbrella.Fitted> walls = new TreeMap<>();
        walls.put("west", new Umbrella.Fitted(new Frame(new Spot(-200, 0, 0)), box(20, 400, 2_000)));
        walls.put("east", new Umbrella.Fitted(new Frame(new Spot(200, 0, 0)), box(20, 400, 2_000)));
        walls.put("roof", new Umbrella.Fitted(new Frame(new Spot(0, 400, 0)), box(420, 20, 2_000)));
        final Scene scene = with("a garage", new Made(walls), new Frame());
        Spot at = new Spot(0, 0, -1_500);
        for (int step = 0; step < 120; step++) {
            final Settled settled = tick(scene, at, 0, 3_000);
            assertEquals(List.of(), settled.met());
            at = settled.at().at();
        }
        assertEquals(1_500, at.along(), 1e-6);
        assertEquals("a garage / east", tick(scene, new Spot(80, 0, 0), 60, 3_000).met().getFirst().what().toString());
    }

    @Test
    void whatIsUnderItOrOverItIsNotInItsWay() {
        final Changes changes = new Scene().changes().rooted("the road", box(100_000, 5, 100_000), new Frame())
                .rooted("a kerb", box(1_000, 20, 1_000), new Frame(new Spot(0, 0, 700)))
                .rooted("a bridge", box(1_000, 50, 1_000), new Frame(new Spot(0, 400, 700)));
        assertEquals(List.of(), tick(changes.scene(), new Spot(0, 0, 0), 0, 5_000).met());
    }

    @Test
    void inACornerItStaysWhereItIsClearAndNeverEndsInEitherWall() {
        final Scene scene = new Scene().changes().rooted("ahead", box(4_000, 300, 20), new Frame(new Spot(0, 0, 400)))
                .rooted("beside", box(20, 300, 4_000), new Frame(new Spot(400, 0, 0))).scene();
        Spot at = new Spot(0, 0, 0);
        for (int step = 0; step < 60; step++) {
            at = tick(scene, at, 40, 2_000).at().at();
            final Way still = new Way(new Frame(at, 40), new Frame(at, 40));
            assertTrue(colliding.clear(scene, new Nearby(any -> true), car, still), "in a wall at " + at);
        }
    }

    @Test
    void oneSetDownInAThingMayGoOutOfItAndNoFurtherIn() {
        final Scene scene = with("a wall", box(1_000, 300, 20), new Frame(new Spot(0, 0, 255)));
        assertEquals(0, tick(scene, new Spot(0, 0, 0), 0, 2_000).at().at().along(), 1e-6);
        assertTrue(tick(scene, new Spot(0, 0, 0), 0, -2_000).at().at().along() < -16);
    }

    @Test
    void aSolidThatDoesNotSayItBulgesIsMetInTheSamePlace() {
        final Bounds bounds = new Bounds(new Spot(-10, 0, -60), new Spot(10, 300, 60));
        final Form plain = new Boxed(bounds);
        final Form unsaid = plain::off;
        final Frame stands = new Frame(new Spot(40, 0, 330), 25);
        final Settled one = tick(with("said", new Plain(bounds, plain), stands), new Spot(0, 0, 0), 10, 6_000);
        final Settled other = tick(with("unsaid", new Plain(bounds, unsaid), stands), new Spot(0, 0, 0), 10, 6_000);
        assertFalse(one.met().isEmpty());
        assertEquals(0, one.at().at().minus(other.at().at()).length(), 1);
        assertEquals(0, one.met().getFirst().out().minus(other.met().getFirst().out()).length(), 0.02);
    }

    @Test
    void aGabledHouseTurnedSomeWayIsMetAtItsWall() {
        final Spot[] ends = new Spot[10];
        for (int end = 0; end < 2; end++) {
            final double z = end == 0 ? -500 : 500;
            ends[5 * end] = new Spot(-350, -400, z);
            ends[5 * end + 1] = new Spot(350, -400, z);
            ends[5 * end + 2] = new Spot(350, 300, z);
            ends[5 * end + 3] = new Spot(0, 480, z);
            ends[5 * end + 4] = new Spot(-350, 300, z);
        }
        final Faceted house = new Faceted(List.of(List.of(ends[0], ends[1], ends[2], ends[3], ends[4]), List.of(ends[5],
                ends[6], ends[7], ends[8], ends[9]), List.of(ends[0], ends[1], ends[6], ends[5]), List.of(ends[1],
                        ends[2], ends[7], ends[6]), List.of(ends[2], ends[3], ends[8], ends[7]), List.of(ends[3],
                                ends[4], ends[9], ends[8]), List.of(ends[4], ends[0], ends[5], ends[9])));
        final Scene scene = with("a house", new Plain(house.bounds(), house), new Frame(new Spot(700, 0, 0), 90));
        // its long side lies along the way across, so its gable is at 200 across
        final Settled settled = tick(scene, new Spot(-80, 0, 0), 90, 6_000);
        assertEquals(-50, settled.at().at().across(), 1);
        assertEquals(-1, settled.met().getFirst().out().across(), 0.01);
    }
}
