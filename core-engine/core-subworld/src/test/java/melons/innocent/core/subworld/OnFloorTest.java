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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Walking on a building's floors, by buildings paired with walking. From the open ground a walker goes onto the
 * floor of an open ground storey lying a little over it, the engine for floors taking over from the engine for the
 * open. On an upper floor it walks from one slab onto the next, through a doorway in a wall and not through the
 * wall, and at a stairwell, where no slab is and the floor below is too far down, it walks off. Of the
 * floors one over another, what is under its feet is the one it is on. The engine for floors refuses the open
 * ground, and the engine for the open a floor.
 */
class OnFloorTest {

    private static final double TICK = 1.0 / 120;

    private final Pairing pairing = new Pairing(new SubWorlds().tree(), new SubEngines().tree());
    private final Pacing.Figure figure = new Pacing.Figure(64, 188, 30);
    private final Walkable ground = new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1);
    /** The floor of an open ground storey, 4 cm up, from 3 m along to 15 m. */
    private final Walkable deck = new Slabs("the block, its ground floor", new SubWorlds.BlockOfFlats(), 4,
            List.of(box(-600, -14, 300, 600, 4, 1_500)), 1);
    /** A floor 3.62 m up: two slabs with a stairwell 2 m wide between them, from 7 m along to 9 m. */
    private final Walkable upper = new Slabs("the block, its floor 3.6 m up", new SubWorlds.BlockOfFlats(), 362,
            List.of(box(-600, 344, 300, 600, 362, 700), box(-600, 344, 900, 600, 362, 1_500)), 1);

    private Bounds box(final double a0, final double u0, final double l0, final double a1, final double u1,
                       final double l1) {
        return new Bounds(new Spot(a0, u0, l0), new Spot(a1, u1, l1));
    }

    private Afoot afoot() {
        final SubEngines.GenericWalking walking = new SubEngines.GenericWalking();
        return new Afoot(new Grounds(List.of(ground, deck, upper), pairing, Map.of(
                new Pairing.Pair(new SubWorlds.GenericOpenGround(), walking), new OnSmooth(),
                new Pairing.Pair(new SubWorlds.GenericBuilding(), walking), new OnFloor()), walking), 60);
    }

    private Afoot.Stood walked(final Afoot.Stood first, final Spot wanted, final Room room, final int ticks) {
        final Afoot afoot = afoot();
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
    void fromTheOpenGroundItGoesOntoTheFloorOfAnOpenGroundStoreyAndTheFloorsEngineTakesOver() {
        final Afoot.Stood stood = walked(standing(ground, 0, 0, 0), new Spot(0, 0, 320), box -> true, 300);
        assertEquals("the block, its ground floor", stood.on().provider());
        assertEquals(4, stood.trod().feet().up(), 1e-9);
        assertTrue(afoot().grounds().pacing(stood.on()).orElseThrow() instanceof OnFloor);
        assertTrue(afoot().grounds().pacing(ground).orElseThrow() instanceof OnSmooth);
    }

    @Test
    void onAnUpperFloorItGoesThroughADoorwayAndNotThroughTheWallAndWalksOffIntoAStairwell() {
        // a wall across the floor at 5 m along, with a doorway a metre wide about its middle
        final List<Bounds> wall = List.of(box(-600, 362, 500, -50, 642, 512), box(50, 362, 500, 600, 642, 512),
                box(-50, 572, 500, 50, 642, 512));
        final Room room = box -> wall.stream().noneMatch(box::overlaps);
        Afoot.Stood through = standing(upper, 0, 362, 400);
        for (int tick = 0; tick < 240 && through.came() != Afoot.Came.WALKED_OFF; tick++) {
            through = afoot().stepped(through.trod(), through.on(), new Pacing.Asked(new Spot(0, 0, 320)), figure,
                    room, TICK);
        }
        assertEquals(362, through.trod().feet().up(), 1e-9, "on its floor still");
        assertTrue(through.trod().feet().along() > 700 && through.trod().feet().along() < 704,
                "through the doorway and off the stairwell's edge: " + through.trod().feet());
        assertEquals(Afoot.Came.WALKED_OFF, through.came());
        final Afoot.Stood barred = walked(standing(upper, 300, 362, 400), new Spot(0, 0, 320), room, 240);
        assertTrue(barred.trod().feet().along() < 500 - 31, "stopped by the wall: " + barred.trod().feet());
    }

    @Test
    void ofFloorsOneOverAnotherWhatIsUnderItsFeetIsTheOneItIsOn() {
        final Grounds grounds = afoot().grounds();
        assertEquals("the block, its floor 3.6 m up", grounds.under(new Spot(0, 400, 500), 0, 60).orElseThrow()
                .on().provider(), "sinking onto the upper floor from just over it");
        assertEquals("the block, its ground floor", grounds.under(new Spot(0, 30, 500), 0, 60).orElseThrow()
                .on().provider(), "and onto the ground floor from under the upper one");
        assertEquals("the block, its ground floor", grounds.under(new Spot(0, 30, 800), 0, 60).orElseThrow()
                .on().provider(), "under the stairwell, the ground floor");
        assertTrue(grounds.under(new Spot(0, 400, 800), 0, 60).isEmpty(), "and over the stairwell, nothing in reach");
    }

    @Test
    void eachEngineRefusesTheOthersSurface() {
        final Trod trod = new Trod(new Spot(0, 0, 0));
        final Pacing.Asked asked = new Pacing.Asked(new Spot(0, 0, 320));
        assertThrows(IllegalArgumentException.class,
                () -> new OnFloor().paced(trod, asked, figure, ground, box -> true, TICK));
        assertThrows(IllegalArgumentException.class,
                () -> new OnSmooth().paced(trod, asked, figure, deck, box -> true, TICK));
    }
}
