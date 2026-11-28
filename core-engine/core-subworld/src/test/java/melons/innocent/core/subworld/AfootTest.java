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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Walking in the open, and what the world outside decides. A walker asked ahead comes to its speed and goes, its
 * feet on its surface. Where there is no room it stops, and goes on the way it is not barred. It steps up onto a
 * pavement lying a little over the ground, and walking off the pavement's edge its engine says it has left and the
 * world lands it on the ground below. Off the edge of a platform too high to drop from, it stays at the edge. A
 * surface whose kind no engine is bound for is never landed on. The same ticks made twice come out the same.
 */
class AfootTest {

    private static final double TICK = 1.0 / 120;

    private final Pairing pairing = new Pairing(new SubWorlds().tree(), new SubEngines().tree());
    private final Pacing.Figure figure = new Pacing.Figure(64, 188, 20);
    private final Room open = box -> true;
    private final Walkable ground = new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1);

    private Bounds box(final double a0, final double u0, final double l0, final double a1, final double u1,
                       final double l1) {
        return new Bounds(new Spot(a0, u0, l0), new Spot(a1, u1, l1));
    }

    private Afoot afoot(final Walkable... more) {
        final List<Walkable> surfaces = new java.util.ArrayList<>(List.of(ground));
        surfaces.addAll(List.of(more));
        return new Afoot(new Grounds(surfaces, pairing, Map.of(new Pairing.Pair(new SubWorlds.GenericOpenGround(),
                new SubEngines.GenericWalking()), new InTheOpen()), new SubEngines.GenericWalking()), 60);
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
        return new Afoot.Stood(new Trod(new Spot(across, up, along)), on, Afoot.Came.KEPT);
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
    void whereThereIsNoRoomItStopsAndGoesOnTheWayItIsNotBarred() {
        // a wall across its way, from 3 m along
        final Bounds wall = box(-10_000, 0, 300, 10_000, 300, 320);
        final Room room = box -> !box.overlaps(wall);
        final Afoot.Stood stood = walked(afoot(), standing(ground, 0, 0, 0), new Spot(200, 0, 320), room, 480);
        assertTrue(stood.trod().feet().along() < 300 - 31, "stopped before the wall: " + stood.trod().feet());
        assertTrue(stood.trod().feet().along() > 250, "and close to it");
        assertTrue(stood.trod().feet().across() > 700, "and gone on along it");
    }

    @Test
    void itStepsUpOntoAPavementAndOffItsEdgeIsLandedOnTheGroundBelow() {
        // a pavement 12 cm high, from 2 m to 6 m along
        final Walkable pavement = new Topped("the pavement", new SubWorlds.GenericOpenGround(),
                List.of(box(-500, 0, 200, 500, 12, 600)), 1);
        final Afoot afoot = afoot(pavement);
        final Afoot.Stood on = walked(afoot, standing(ground, 0, 0, 0), new Spot(0, 0, 320), open, 150);
        assertEquals("the pavement", on.on().provider(), "stepped up onto it");
        assertEquals(12, on.trod().feet().up(), 1e-9);
        final Afoot.Stood off = walked(afoot, on, new Spot(0, 0, 320), open, 200);
        assertEquals("the ground", off.on().provider(), "walked off its far edge and landed on the ground");
        assertEquals(0, off.trod().feet().up(), 1e-9);
        assertTrue(off.trod().feet().along() > 600);
    }

    @Test
    void offTheEdgeOfAPlatformTooHighToDropFromItStaysAtTheEdge() {
        final Walkable platform = new Topped("the platform", new SubWorlds.GenericOpenGround(),
                List.of(box(-500, 0, -500, 500, 300, 500)), 1);
        final Afoot afoot = afoot(platform);
        final Afoot.Stood stood = walked(afoot, standing(platform, 0, 300, 0), new Spot(0, 0, 320), open, 480);
        assertEquals("the platform", stood.on().provider());
        assertEquals(300, stood.trod().feet().up(), 1e-9);
        assertTrue(stood.trod().feet().along() <= 500 && stood.trod().feet().along() > 495, "at its edge");
        assertEquals(Afoot.Came.STAYED_AT_THE_EDGE, stood.came());
    }

    @Test
    void aSurfaceWhoseKindNoEngineIsBoundForIsNeverLandedOn() {
        // a deck of an elevated road 12 cm over the ground: nothing is bound to walk an elevated road
        final Walkable deck = new Topped("the deck", new SubWorlds.GenericElevatedRoad(),
                List.of(box(-500, 0, 200, 500, 12, 600)), 1);
        final Afoot afoot = afoot(deck);
        final Afoot.Stood stood = walked(afoot, standing(ground, 0, 0, 0), new Spot(0, 0, 320), open, 300);
        assertEquals("the ground", stood.on().provider(), "it walks on under it, on the ground");
        assertFalse(afoot.grounds().under(new Spot(0, 12, 400), 20, 60).map(landed -> landed.on() == deck)
                .orElse(false));
    }

    @Test
    void theSameTicksMadeTwiceComeOutTheSame() {
        final Afoot afoot = afoot();
        assertEquals(walked(afoot, standing(ground, 0, 0, 0), new Spot(120, 0, 320), open, 500).trod(),
                walked(afoot, standing(ground, 0, 0, 0), new Spot(120, 0, 320), open, 500).trod());
    }
}
