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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A stair walked, its treads being tops of its pieces and nothing more. Up a flight of sixteen treads a walker goes
 * at its own pace, as fast over the ground as on the level, its feet on a tread at every step, with no climbing;
 * and down it again as fast. A wall beside the stair still stops it.
 */
class StairsTest {

    private static final double TICK = 1.0 / 120;
    private static final double RISE = 17.5;
    private static final double GOING = 28;
    private static final int TREADS = 16;

    private final Pairing pairing = new Pairing(new SubWorlds().tree(), new SubEngines().tree());
    private final Pacing.Figure figure = new Pacing.Figure(64, 188, 30);
    private final Walkable ground = new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1);

    /** A flight from 2 m along: each tread a block from the ground up, 1.2 m wide; and a landing 3 m long. */
    private Pieces stair() {
        final List<Bounds> parts = new ArrayList<>();
        for (int tread = 0; tread < TREADS; tread++) {
            parts.add(new Bounds(new Spot(-60, 0, 200 + tread * GOING),
                    new Spot(60, (tread + 1) * RISE, 200 + (tread + 1) * GOING)));
        }
        parts.add(new Bounds(new Spot(-60, 0, 200 + TREADS * GOING),
                new Spot(60, TREADS * RISE, 500 + TREADS * GOING)));
        return new Pieces(parts);
    }

    private Afoot afoot(final Pieces stair) {
        final SubEngines.GenericWalking walking = new SubEngines.GenericWalking();
        return new Afoot(new Grounds(List.of(ground, new Topside("the stair", new SubWorlds.GenericBuilding(), stair,
                1)), pairing, Map.of(new Pairing.Pair(new SubWorlds.GenericOpenGround(), walking), new OnSmooth(),
                new Pairing.Pair(new SubWorlds.GenericBuilding(), walking), new OnFloor()), walking), 60);
    }

    @Test
    void upAFlightItGoesAtItsOwnPaceItsFeetOnATreadAtEveryStepAndDownAgainAsFast() {
        final Pieces stair = stair();
        final Afoot afoot = afoot(stair);
        Afoot.Stood stood = new Afoot.Stood(new Trod(new Spot(0, 0, 100)), ground, new Footing(0, 1),
                Afoot.Came.KEPT);
        int up = 0;
        while (stood.trod().feet().along() < 300 + TREADS * GOING && up < 2_000) {
            stood = afoot.stepped(stood.trod(), stood.on(), new Pacing.Asked(new Spot(0, 0, 320)), figure,
                    stair::clear, TICK);
            up++;
        }
        final double far = 200 + TREADS * GOING;
        assertEquals("the stair", stood.on().provider());
        assertEquals(TREADS * RISE, stood.trod().feet().up(), 0.5, "on the landing at the top");
        assertTrue(up * TICK < far / 320 + 0.5, "in the time the way takes at a walk, and a little: " + up * TICK
                + " s for " + far / 100 + " m");
        int down = 0;
        while (stood.trod().feet().along() > 100 && down < 2_000) {
            stood = afoot.stepped(stood.trod(), stood.on(), new Pacing.Asked(new Spot(0, 0, -320)), figure,
                    stair::clear, TICK);
            down++;
        }
        assertEquals("the ground", stood.on().provider(), "down again");
        assertEquals(0, stood.trod().feet().up(), 0.5);
        assertTrue(down * TICK < far / 320 + 0.5, "as fast: " + down * TICK + " s");
    }

    @Test
    void aWallBesideTheStairStillStopsIt() {
        final List<Bounds> wall = List.of(new Bounds(new Spot(100, 0, -1_000), new Spot(120, 300, 1_000)));
        final Pieces pieces = new Pieces(wall);
        Afoot.Stood stood = new Afoot.Stood(new Trod(new Spot(0, 0, 0)), ground, new Footing(0, 1), Afoot.Came.KEPT);
        for (int tick = 0; tick < 240; tick++) {
            stood = afoot(pieces).stepped(stood.trod(), stood.on(), new Pacing.Asked(new Spot(320, 0, 0)), figure,
                    pieces::clear, TICK);
        }
        assertTrue(stood.trod().feet().across() < 100 - 31 && stood.trod().feet().across() > 60,
                "stopped by its trunk at the wall: " + stood.trod().feet());
    }
}
