package melons.innocent.core.subworld;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Pairing;
import melons.innocent.physics.existences.SubEngines;
import melons.innocent.physics.existences.SubWorlds;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Free fall, the jump, and what the world decides of a landing. Let go three metres up, a thing falls as the
 * reckoning says and is stood on the ground, going on over it as it went. It comes down onto a roof under it and
 * not through it to the ground. A wall stops it sideways and it falls on. Over something that leaves it no room and
 * is no surface to walk on, it comes to rest there, falling no further and landed on nothing. On the Moon it falls
 * more slowly. A jump straight up from a stand rises as high as its speed gives, a hop less; asked ahead from a
 * stand it goes forward and lower; at a run it goes as high as straight up and is carried on.
 */
class DescentTest {

    private static final double TICK = 1.0 / 120;
    private static final double EARTH = 981;

    private final Pairing pairing = new Pairing(new SubWorlds().tree(), new SubEngines().tree());
    private final Pacing.Figure figure = new Pacing.Figure(64, 188, 30);
    private final Room open = box -> true;
    private final Walkable ground = new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1);
    private final Walkable roof = new Strip("the roof", new SubWorlds.GenericOpenGround(), new Spot(0, 250, 2_000),
            new Spot(0, 250, 3_000), 500, 0, 1);

    private Descent descent(final double pull) {
        return new Descent(new Grounds(List.of(ground, roof), pairing, Map.of(new Pairing.Pair(
                new SubWorlds.GenericOpenGround(), new SubEngines.GenericWalking()), new OnSmooth()),
                new SubEngines.GenericWalking()), new FreeFall(), pull);
    }

    /**
     * How a fall came out.
     *
     * @param came  the last tick
     * @param ticks how many ticks it took
     * @param peak  the highest its feet were
     */
    private record Fall(Descent.Came came, int ticks, double peak) {
    }

    /** {@code first} fallen until it comes down, or for {@code most} ticks. */
    private Fall fallen(final Fell first, final Room room, final double pull, final int most) {
        Descent.Came came = new Descent.Came(first, java.util.Optional.empty());
        double peak = first.feet().up();
        int ticks = 0;
        while (ticks < most && came.landed().isEmpty()) {
            came = descent(pull).stepped(came.fell(), figure, room, TICK);
            peak = Math.max(peak, came.fell().feet().up());
            ticks++;
        }
        return new Fall(came, ticks, peak);
    }

    @Test
    void letGoThreeMetresUpItFallsAsTheReckoningSaysAndIsStoodOnTheGroundGoingOnAsItWent() {
        final Fall fall = fallen(new Fell(new Spot(0, 300, 0), new Spot(200, 0, 0)), open, EARTH, 1_000);
        assertEquals("the ground", fall.came().landed().orElseThrow().on().provider());
        assertEquals(Math.sqrt(2 * 300 / EARTH), fall.ticks() * TICK, 2 * TICK, "the time a fall of 3 m takes");
        assertEquals(0, fall.came().trod().feet().up(), 1e-9, "on the ground");
        assertEquals(200 * fall.ticks() * TICK, fall.came().trod().feet().across(), 1e-6, "carried on sideways");
        assertEquals(200, fall.came().trod().speed(), 1e-9, "and going on over the ground as it went");
    }

    @Test
    void itComesDownOntoARoofUnderItAndNotThroughItToTheGround() {
        final Fall fall = fallen(new Fell(new Spot(0, 600, 2_500), new Spot(0, 0, 0)), open, EARTH, 1_000);
        assertEquals("the roof", fall.came().landed().orElseThrow().on().provider());
        assertEquals(250, fall.came().trod().feet().up(), 1e-9);
    }

    @Test
    void aWallStopsItSidewaysAndItFallsOn() {
        final Bounds wall = new Bounds(new Spot(300, 0, -1_000), new Spot(320, 2_000, 1_000));
        final Fall fall = fallen(new Fell(new Spot(0, 900, 0), new Spot(600, 0, 0)), box -> !box.overlaps(wall),
                EARTH, 1_000);
        assertEquals("the ground", fall.came().landed().orElseThrow().on().provider());
        assertTrue(fall.came().trod().feet().across() < 300 - 31 && fall.came().trod().feet().across() > 250,
                "stopped at the wall: " + fall.came().trod().feet());
        assertEquals(0, fall.came().trod().speed(), 1e-9, "and going no way over the ground");
    }

    @Test
    void overWhatLeavesItNoRoomAndIsNoSurfaceItComesToRestThereLandedOnNothing() {
        // a block four metres high under it, which nothing is bound to walk on and which is no surface at all
        final Bounds block = new Bounds(new Spot(-500, 0, -500), new Spot(500, 400, 500));
        final Fall fall = fallen(new Fell(new Spot(0, 900, 0), new Spot(0, 0, 0)), box -> !box.overlaps(block),
                EARTH, 600);
        assertTrue(fall.came().landed().isEmpty(), "landed on nothing");
        assertTrue(fall.came().fell().feet().up() >= 400 - 30 - 1e-6 && fall.came().fell().feet().up() < 400,
                "held by the block, its feet within what a figure walks over of its top: "
                        + fall.came().fell().feet());
        assertTrue(Math.abs(fall.came().fell().going().up()) < 10, "and not falling");
    }

    @Test
    void steppedOffAWallsTopWithAShoulderStillOverItItSlipsClearAndComesDownOnTheGround() {
        // a parapet half a metre thick and 1.22 m high; its feet 20 cm past the wall's face, its trunk 12 cm over it
        final Bounds wall = new Bounds(new Spot(-50, 0, -1_000), new Spot(0, 122, 1_000));
        final Fall fall = fallen(new Fell(new Spot(20, 122, 0), new Spot(0, 0, 0)), box -> !box.overlaps(wall),
                EARTH, 600);
        assertEquals("the ground", fall.came().landed().orElseThrow().on().provider(),
                "not left hanging by its shoulder: " + fall.came().fell().feet());
        assertEquals(0, fall.came().fell().feet().up(), 1e-6);
        assertTrue(fall.came().fell().feet().across() >= 32 && fall.came().fell().feet().across() < 40,
                "slipped just clear of the wall: " + fall.came().fell().feet());
    }

    @Test
    void onTheMoonItFallsMoreSlowly() {
        final Fell first = new Fell(new Spot(0, 300, 0), new Spot(0, 0, 0));
        assertEquals(Math.sqrt(2 * 300 / 162.0), fallen(first, open, 162, 2_000).ticks() * TICK, 2 * TICK);
    }

    @Test
    void aJumpStraightUpRisesAsHighAsItsSpeedGivesAndAHopLess() {
        final Leap leap = new Leap();
        final Trod stood = new Trod(new Spot(0, 0, 0));
        final Fall full = fallen(leap.leapt(stood, new Spot(0, 0, 0), 400, leap.share(1)), open, EARTH, 1_000);
        assertEquals(400.0 * 400 / (2 * EARTH), full.peak(), 0.5, "a full jump at 4 m a second: 82 cm");
        assertEquals("the ground", full.came().landed().orElseThrow().on().provider(), "and down again");
        final Fall hop = fallen(leap.leapt(stood, new Spot(0, 0, 0), 400, leap.share(0)), open, EARTH, 1_000);
        assertEquals(0.4 * 400 * 400 / (2 * EARTH), hop.peak(), 0.5, "a hop has four tenths of it");
        assertEquals(1, leap.share(0.7), 1e-9);
        assertEquals(0.7, leap.share(0.35), 1e-9, "half gathered");
    }

    @Test
    void askedAheadFromAStandItGoesForwardAndLowerAndAtARunAsHighAsStraightUpAndCarriedOn() {
        final Leap leap = new Leap();
        final Fell ahead = leap.leapt(new Trod(new Spot(0, 0, 0)), new Spot(0, 0, 760), 400, 1);
        final Fall forward = fallen(ahead, open, EARTH, 1_000);
        assertEquals(400 / Math.sqrt(2), ahead.going().along(), 1e-6, "half its budget sends it ahead");
        assertTrue(forward.peak() < 45 && forward.peak() > 35, "so it rises half as high: " + forward.peak());
        assertTrue(forward.came().trod().feet().along() > 100, "and comes down ahead of where it stood");
        final Fell running = leap.leapt(new Trod(new Spot(0, 0, 0), new Spot(0, 0, 760)), new Spot(0, 0, 760), 400,
                1);
        final Fall carried = fallen(running, open, EARTH, 1_000);
        assertEquals(400.0 * 400 / (2 * EARTH), carried.peak(), 0.5, "lacking nothing, all of it goes upward");
        assertTrue(carried.came().trod().feet().along() > 550, "and its run carries it on: "
                + carried.came().trod().feet());
    }
}
