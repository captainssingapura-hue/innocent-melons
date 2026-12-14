package melons.innocent.core.subworld;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Pairing;
import melons.innocent.physics.existences.SubEngines;
import melons.innocent.physics.existences.SubWorlds;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Walking on open, smooth surfaces, and what the world outside decides. A walker asked ahead comes to its speed
 * and goes, its feet on its surface. Where there is no room it stops, and goes on the way it is not barred; a thing
 * lower than it steps over bars nothing. Up a ramp its feet are on the ramp all the way, and the ramp says how it
 * rises. It runs up onto a kerb without a jump in its height, and off the kerb's far side onto the road. Off the
 * edge of a platform too high to step down from, it walks off onto nothing. A surface no engine is bound for is
 * never gone onto, and one not declared smooth is refused by the engine. The same ticks made twice come out the same.
 */
class AfootTest {

    private static final double TICK = 1.0 / 120;

    private final Pairing pairing = new Pairing(new SubWorlds().tree(), new SubEngines().tree());
    private final Pacing.Figure figure = new Pacing.Figure(64, 188, 30);
    private final Room open = box -> true;
    private final Walkable ground = new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1);

    private Bounds box(final double a0, final double u0, final double l0, final double a1, final double u1,
                       final double l1) {
        return new Bounds(new Spot(a0, u0, l0), new Spot(a1, u1, l1));
    }

    /** A level strip 10 m wide, from so far along to so far, so high. */
    private Strip level(final String name, final double from, final double to, final double high) {
        return new Strip(name, new SubWorlds.GenericOpenGround(), new Spot(0, high, from), new Spot(0, high, to),
                500, 0, 1);
    }

    private Afoot afoot(final Walkable... more) {
        final List<Walkable> surfaces = new ArrayList<>(List.of(ground));
        surfaces.addAll(List.of(more));
        return new Afoot(new Grounds(surfaces, pairing, Map.of(new Pairing.Pair(new SubWorlds.GenericOpenGround(),
                new SubEngines.GenericWalking()), new OnSmooth()), new SubEngines.GenericWalking()), 60);
    }

    /** The walker after so many ticks asked to go as {@code wanted} says, from {@code first}. */
    private Afoot.Stood walked(final Afoot afoot, final Afoot.Stood first, final Spot wanted, final Room room,
                               final int ticks) {
        Afoot.Stood stood = first;
        for (int tick = 0; tick < ticks; tick++) {
            stood = afoot.stepped(stood.trod(), stood.on(), new Pacing.Asked(wanted), figure, room, TICK);
        }
        return stood;
    }

    private Afoot.Stood standing(final Walkable on, final double across, final double up, final double along) {
        return new Afoot.Stood(new Trod(new Spot(across, up, along)), on, new Footing(up, 1), Afoot.Came.KEPT);
    }

    @Test
    void askedAheadItComesToItsSpeedAndGoesItsFeetOnItsSurface() {
        final Afoot.Stood stood = walked(afoot(), standing(ground, 0, 0, 0), new Spot(0, 0, 320), open, 240);
        assertEquals(320, stood.trod().speed(), 1, "at the speed it was asked");
        assertEquals(0, stood.trod().feet().up(), 1e-9, "on the ground");
        assertTrue(stood.trod().feet().along() > 590 && stood.trod().feet().along() < 640,
                "two seconds at 3.2 m a second, less the tenth of a second it took to get going");
        assertEquals(Afoot.Came.KEPT, stood.came());
    }

    @Test
    void whereThereIsNoRoomItStopsAndGoesOnTheWayItIsNotBarredAndALowThingBarsNothing() {
        // a wall across its way, from 3 m along
        final Bounds wall = box(-10_000, 0, 300, 10_000, 300, 320);
        final Afoot.Stood stood = walked(afoot(), standing(ground, 0, 0, 0), new Spot(200, 0, 320),
                box -> !box.overlaps(wall), 480);
        assertTrue(stood.trod().feet().along() < 300 - 31, "stopped before the wall: " + stood.trod().feet());
        assertTrue(stood.trod().feet().along() > 250, "and close to it");
        assertTrue(stood.trod().feet().across() > 700, "and gone on along it");
        // a kerb stone 25 cm high in the same place is lower than it steps over, and bars nothing
        final Bounds stone = box(-10_000, 0, 300, 10_000, 25, 320);
        assertTrue(walked(afoot(), standing(ground, 0, 0, 0), new Spot(0, 0, 320), box -> !box.overlaps(stone), 480)
                .trod().feet().along() > 1_000, "walked over");
    }

    @Test
    void upARampItsFeetAreOnTheRampAllTheWayAndTheRampSaysHowItRises() {
        // a ramp of 8 in 100 from the ground at 2 m along, 50 m long
        final Strip ramp = new Strip("the ramp", new SubWorlds.GenericOpenGround(), new Spot(0, 0, 200),
                new Spot(0, 400, 5_200), 500, 0.025, 1);
        final Afoot afoot = afoot(ramp);
        Afoot.Stood stood = standing(ground, 0, 0, 0);
        for (int tick = 0; tick < 1_200; tick++) {
            stood = afoot.stepped(stood.trod(), stood.on(), new Pacing.Asked(new Spot(0, 0, 320)), figure, open, TICK);
            if (stood.on() == ramp) {
                assertEquals(ramp.at(stood.trod().feet().across(), stood.trod().feet().along()).orElseThrow().high(),
                        stood.trod().feet().up(), 0.5, "on the ramp at " + stood.trod().feet());
            }
        }
        assertEquals("the ramp", stood.on().provider());
        assertTrue(stood.trod().feet().up() > 200, "well up it: " + stood.trod().feet());
        assertEquals(0.08, stood.footing().rises(new Spot(0, 0, 1)), 1e-6, "rising 8 in 100 the way it climbs");
        assertEquals(-0.025, ramp.at(100, 1_000).orElseThrow().rises(new Spot(1, 0, 0)), 1e-6,
                "and falling away from its crown");
    }

    @Test
    void itRunsUpOntoAKerbWithoutAJumpInItsHeightAndOffItOntoTheRoad() {
        // a kerb 15 cm wide and 22 cm high at 3 m along, and beyond it a road 7 cm high
        final Strip kerb = level("the kerb", 300, 315, 22);
        final Strip road = level("the road", 315, 1_500, 7);
        final Afoot afoot = afoot(kerb, road);
        Afoot.Stood stood = standing(ground, 0, 0, 0);
        final List<String> on = new ArrayList<>();
        double steepest = 0;
        for (int tick = 0; tick < 180; tick++) {
            final double before = stood.trod().feet().up();
            stood = afoot.stepped(stood.trod(), stood.on(), new Pacing.Asked(new Spot(0, 0, 760)), figure, open, TICK);
            steepest = Math.max(steepest, Math.abs(stood.trod().feet().up() - before));
            if (on.isEmpty() || !on.getLast().equals(stood.on().provider())) {
                on.add(stood.on().provider());
            }
        }
        assertEquals(List.of("the ground", "the kerb", "the road"), on);
        assertEquals(7, stood.trod().feet().up(), 1e-9, "on the road");
        assertTrue(steepest < 5, "its feet never rose or sank more than a few centimetres in a tick: " + steepest);
    }

    @Test
    void offTheEdgeOfAPlatformTooHighToStepDownFromItWalksOffOntoNothing() {
        final Strip platform = level("the platform", -500, 500, 300);
        final Afoot afoot = afoot(platform);
        Afoot.Stood stood = standing(platform, 0, 300, 0);
        for (int tick = 0; tick < 480 && stood.came() != Afoot.Came.WALKED_OFF; tick++) {
            stood = afoot.stepped(stood.trod(), stood.on(), new Pacing.Asked(new Spot(0, 0, 320)), figure, open, TICK);
        }
        assertEquals("the platform", stood.on().provider());
        assertEquals(300, stood.trod().feet().up(), 1e-9);
        assertTrue(stood.trod().feet().along() > 500 && stood.trod().feet().along() < 504, "just past its edge");
        assertEquals(320, stood.trod().speed(), 1, "going as it was");
        assertEquals(Afoot.Came.WALKED_OFF, stood.came());
    }

    @Test
    void aSurfaceNoEngineIsBoundForIsNeverGoneOntoAndOneNotSmoothIsRefused() {
        // a deck of an elevated road 12 cm over the ground: nothing is bound to walk an elevated road
        final Walkable deck = new Strip("the deck", new SubWorlds.GenericElevatedRoad(), new Spot(0, 12, 200),
                new Spot(0, 12, 600), 500, 0, 1);
        final Afoot afoot = afoot(deck);
        final Afoot.Stood stood = walked(afoot, standing(ground, 0, 0, 0), new Spot(0, 0, 320), open, 300);
        assertEquals("the ground", stood.on().provider(), "it walks on under it, on the ground");
        assertFalse(afoot.grounds().under(new Spot(0, 12, 400), 20, 60).map(landed -> landed.on() == deck)
                .orElse(false));
        // the tops of boxes are no smooth surface
        final Walkable stair = new Topped("the stair", new SubWorlds.GenericOpenGround(),
                List.of(box(-500, 0, 0, 500, 15, 100)), 1);
        assertThrows(IllegalArgumentException.class, () -> new OnSmooth().paced(new Trod(new Spot(0, 15, 50)),
                new Pacing.Asked(new Spot(0, 0, 320)), figure, stair, open, TICK));
    }

    @Test
    void theSameTicksMadeTwiceComeOutTheSame() {
        final Afoot afoot = afoot();
        assertEquals(walked(afoot, standing(ground, 0, 0, 0), new Spot(120, 0, 320), open, 500).trod(),
                walked(afoot, standing(ground, 0, 0, 0), new Spot(120, 0, 320), open, 500).trod());
    }
}
