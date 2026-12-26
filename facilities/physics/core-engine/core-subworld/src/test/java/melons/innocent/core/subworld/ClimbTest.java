package melons.innocent.core.subworld;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Pairing;
import melons.innocent.physics.existences.SubEngines;
import melons.innocent.physics.existences.SubWorlds;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What there is to stand on, worked out from a thing's pieces, and a walker climbing onto it of itself. A thing's
 * pieces say what its top is under a spot, the one at or under a height where they lie one over another, and the
 * same pieces bar a box. A walker held by a wall a metre high, asked on into it, begins a climb, which takes the
 * while it says and leaves it standing on the wall's top, which nobody said was a surface; walking on, it goes off
 * the far side and falls to the ground. A wall higher than it climbs is not climbed, nor a ledge with no room on
 * top. Fallen onto the wall's top, it is stood there.
 */
class ClimbTest {

    private static final double TICK = 1.0 / 120;

    private final Pairing pairing = new Pairing(new SubWorlds().tree(), new SubEngines().tree());
    private final Pacing.Figure figure = new Pacing.Figure(64, 188, 30);
    private final Walkable ground = new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1);

    private Bounds box(final double a0, final double u0, final double l0, final double a1, final double u1,
                       final double l1) {
        return new Bounds(new Spot(a0, u0, l0), new Spot(a1, u1, l1));
    }

    private Grounds grounds(final Pieces pieces) {
        final SubEngines.GenericWalking walking = new SubEngines.GenericWalking();
        return new Grounds(List.of(ground, new Topside("the wall", new SubWorlds.GenericBuilding(), pieces, 1)),
                pairing, Map.of(new Pairing.Pair(new SubWorlds.GenericOpenGround(), walking), new OnSmooth(),
                        new Pairing.Pair(new SubWorlds.GenericBuilding(), walking), new OnFloor()), walking);
    }

    /** A wall across the way from 3 m along, half a metre thick and so high. */
    private Pieces wall(final double high) {
        return new Pieces(List.of(box(-1_000, 0, 300, 1_000, high, 350)));
    }

    @Test
    void aThingsPiecesSayItsTopUnderASpotAndTheSamePiecesBarABox() {
        // two slabs one over another, and a post beside them
        final Pieces pieces = new Pieces(List.of(box(0, -20, 0, 500, 0, 500), box(0, 260, 0, 500, 280, 500),
                box(600, 0, 0, 620, 110, 20)));
        assertEquals(Optional.of(0.0), pieces.top(250, 250, 100, 200), "under the upper slab, the lower one's top");
        assertEquals(Optional.of(280.0), pieces.top(250, 250, 300, 200), "from over it, the upper one's");
        assertEquals(Optional.of(110.0), pieces.top(610, 10, 500, 500), "the post's top");
        assertEquals(Optional.empty(), pieces.top(550, 250, 500, 1_000), "between them, nothing");
        assertTrue(pieces.clear(box(100, 10, 100, 164, 198, 164)), "room between the slabs");
        assertTrue(!pieces.clear(box(100, 100, 100, 164, 288, 164)), "and none through the upper one");
    }

    @Test
    void heldByAWallAMetreHighItClimbsOntoItsTopAndWalkingOnGoesOffTheFarSideAndFalls() {
        final Pieces wall = wall(110);
        final Grounds grounds = grounds(wall);
        final Room room = wall::clear;
        final Afoot afoot = new Afoot(grounds, 60);
        final Spot wanted = new Spot(0, 0, 320);
        Afoot.Stood stood = new Afoot.Stood(new Trod(new Spot(0, 0, 0)), ground, new Footing(0, 1), Afoot.Came.KEPT);
        for (int tick = 0; tick < 240; tick++) {
            stood = afoot.stepped(stood.trod(), stood.on(), new Pacing.Asked(wanted), figure, room, TICK);
        }
        assertTrue(stood.trod().feet().along() < 300 - 31 && stood.trod().feet().along() > 250, "held by the wall");
        final Auto.Begun begun = new Auto().climb(stood.trod(), wanted, figure, grounds, room).orElseThrow();
        assertEquals("the wall", begun.onto().on().provider());
        assertEquals(0.5 + 110 / 150.0, begun.climbing().seconds(), 1e-9, "the while a climb of 1.1 m takes");
        assertTrue(begun.climbing().said().startsWith("climbing onto the wall, 1.10 m up"),
                begun.climbing().said());
        Climbing climbing = begun.climbing();
        int ticks = 0;
        while (!climbing.over()) {
            climbing = climbing.stepped(TICK);
            ticks++;
        }
        assertEquals(begun.climbing().seconds(), ticks * TICK, TICK);
        assertEquals(110, climbing.feet().up(), 1e-9, "on the wall's top");
        assertTrue(climbing.feet().along() > 300 && climbing.feet().along() < 350, "over the wall");
        // on the top, which nobody said was a surface, it walks, and off the far side it is on nothing
        stood = new Afoot.Stood(new Trod(climbing.feet()), begun.onto().on(), begun.onto().footing(),
                Afoot.Came.STEPPED_ONTO);
        for (int tick = 0; tick < 120 && stood.came() != Afoot.Came.WALKED_OFF; tick++) {
            stood = afoot.stepped(stood.trod(), stood.on(), new Pacing.Asked(wanted), figure, room, TICK);
        }
        assertEquals(Afoot.Came.WALKED_OFF, stood.came());
        assertTrue(stood.trod().feet().along() > 350, "past the wall's far face");
        Descent.Came came = new Descent.Came(new Fell(stood.trod().feet(), stood.trod().going()), Optional.empty());
        for (int tick = 0; tick < 240 && came.landed().isEmpty(); tick++) {
            came = new Descent(grounds, new FreeFall(), 981).stepped(came.fell(), figure, room, TICK);
        }
        assertEquals("the ground", came.landed().orElseThrow().on().provider(), "and down on the ground beyond");
    }

    @Test
    void aWallHigherThanItClimbsIsNotClimbedNorALedgeWithNoRoomOnTop() {
        final Trod held = new Trod(new Spot(0, 0, 265));
        final Spot wanted = new Spot(0, 0, 320);
        final Pieces high = wall(260);
        assertTrue(new Auto().climb(held, wanted, figure, grounds(high), high::clear).isEmpty(),
                "2.6 m is over a tenth more than its height");
        // a wall a metre high with a slab low over it: nowhere to stand on top
        final Pieces roofed = new Pieces(List.of(box(-1_000, 0, 300, 1_000, 110, 350),
                box(-1_000, 200, 0, 1_000, 220, 600)));
        assertTrue(new Auto().climb(held, wanted, figure, grounds(roofed), roofed::clear).isEmpty());
        assertTrue(new Auto().climb(held, new Spot(0, 0, 0), figure, grounds(wall(110)), wall(110)::clear).isEmpty(),
                "and asked nowhere, it climbs nothing");
    }

    @Test
    void fallenOntoTheWallsTopItIsStoodThere() {
        final Pieces wall = wall(110);
        Descent.Came came = new Descent.Came(new Fell(new Spot(0, 500, 325), new Spot(0, 0, 0)), Optional.empty());
        for (int tick = 0; tick < 240 && came.landed().isEmpty(); tick++) {
            came = new Descent(grounds(wall), new FreeFall(), 981).stepped(came.fell(), figure, wall::clear, TICK);
        }
        assertEquals("the wall", came.landed().orElseThrow().on().provider());
        assertEquals(110, came.trod().feet().up(), 1e-9);
    }
}
