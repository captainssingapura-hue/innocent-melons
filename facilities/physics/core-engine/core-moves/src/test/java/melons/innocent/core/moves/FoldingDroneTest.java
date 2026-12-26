package melons.innocent.core.moves;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Hovering;
import melons.innocent.core.subworld.Pieces;
import melons.innocent.core.subworld.Topside;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.SubWorlds;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The robot dog changing between its feet, its propellers and a fall, among boxes, with nothing else round it. */
class FoldingDroneTest {

    private static final double TICK = 1.0 / 120;
    private static final double[] GROUND = {-5_000, 5_000, -5_000, 5_000, 1};
    private final FoldingDrone engine = new FoldingDrone(new Long(1), 1, 981);
    private Folding now = standing(0, 1);

    /** Boxes, each from so far across and along to so far, how high, and, if said, from how high. */
    private Surroundings boxes(final double[]... boxes) {
        final List<Walkable> surfaces = new ArrayList<>();
        final List<Solid> solids = new ArrayList<>();
        for (final double[] box : boxes) {
            final Pieces pieces = new Pieces(List.of(new Bounds(new Spot(box[0], box.length > 5 ? box[5] : 0, box[2]),
                    new Spot(box[1], box[4], box[3]))));
            surfaces.add(new Topside("box " + surfaces.size(), new SubWorlds.GenericBuilding(), pieces, 1));
            solids.add(new Solid(pieces, Optional.empty()));
        }
        return new Surroundings(surfaces, solids);
    }

    private Folding standing(final double along, final double high) {
        return new Folding(new OnFours(new Spot(0, high, along), 0, new Spot(0, 0, 0), new Pair(high, 0),
                new Pair(high, 0)));
    }

    /** So many seconds asked to go {@code ahead}, on foot or of its speed flying, and to climb or sink. */
    private void asked(final Surroundings around, final double seconds, final double ahead, final double lifts) {
        for (int tick = 0; tick < seconds * 120; tick++) {
            now = engine.stepped(now, new FoldingDrone.Asked(new Spot(0, 0, ahead * 350), new Spot(0, 0, ahead), lifts,
                    0, false, 0, false), around, TICK);
        }
    }

    private void flipped(final Surroundings around) {
        now = engine.stepped(now, new FoldingDrone.Asked(new Spot(0, 0, 0), new Spot(0, 0, 0), 0, 0, false, 0, true),
                around, TICK);
    }

    private boolean stands() {
        return !now.flying() && !now.on().falling();
    }

    @Test
    void itSpreadsItsArmsRisesKeepsItsHeightAndComesDownAndWalksOn() {
        final Surroundings around = boxes(GROUND);
        flipped(around);
        asked(around, 0.4, 1, 0);
        assertTrue(stands() && now.feet().along() < 1, "standing while they go out: " + now);
        asked(around, 3, 0, 0);
        assertTrue(now.flying(), "up");
        assertEquals(41, now.feet().up(), 3, "a little over the ground");
        asked(around, 2, 0, 1);
        final double high = now.feet().up();
        asked(around, 3, 0, 0);
        final double kept = now.feet().up();
        asked(around, 5, 0, 0);
        assertEquals(kept, now.feet().up(), 1, "and it keeps its height");
        assertTrue(high > 600, "climbed: " + high);
        asked(around, 8, 0, -1);
        assertTrue(stands(), "down: " + now);
        assertEquals(1, now.feet().up(), 1e-6);
        asked(around, 1, 1, 0);
        assertEquals(0, now.arms().far(), "its arms are in");
        assertTrue(now.feet().along() > 100, "and it walks: " + now.feet());
    }

    @Test
    void itLandsOnWhatBearsBothItsPairsAndHoversOverWhatDoesNot() {
        final Surroundings table = boxes(GROUND, new double[] {-100, 100, 200, 400, 300});
        final Surroundings post = boxes(GROUND, new double[] {-10, 10, 290, 310, 300});
        for (final Surroundings around : List.of(table, post)) {
            now = new Folding(standing(0, 1).on(), Optional.of(new Hovering(
                    new Spot(0, 500, 300), 0, new Spot(0, 0, 0), new Spot(0, 1, 0))), new Arms(1, true), 1, false);
            asked(around, 6, 0, -1);
            assertEquals(around == table, stands(), "on the table only: " + now);
            assertEquals(300, now.feet().up(), 30);
        }
    }

    @Test
    void fallingItSpreadsItsArmsAndCatchesItselfIfThereIsTheHeightForIt() {
        for (final double high : new double[] {4_000, 250}) {
            final Surroundings around = boxes(GROUND);
            now = new Folding(new FourFooted(new Long(1), 981).dropped(new Spot(0, high, 0), 0, new Spot(0, 0, 0),
                    around));
            asked(around, 0.2, 0, 0);
            flipped(around);
            asked(around, 4, 0, 0);
            if (high > 1_000) {
                assertTrue(now.flying() && now.feet().up() > 1_000, "caught: " + now);
            } else {
                assertTrue(now.feet().up() < 60, "down first: " + now);
            }
        }
    }

    @Test
    void itsPropellersStoppedInTheAirItFallsAndStandsWhereItComesDown() {
        final Surroundings around = boxes(GROUND);
        flipped(around);
        asked(around, 3, 0, 1);
        final double high = now.feet().up();
        flipped(around);
        assertFalse(now.flying());
        asked(around, 0.5, 0, 0);
        assertTrue(now.feet().up() < high - 80, "falling: " + now);
        asked(around, 4, 0, 0);
        assertTrue(stands() && now.arms().far() == 0, "down and folded: " + now);
    }

    @Test
    void besideAWallItDoesNotSpreadThemAndSaysSo() {
        final Surroundings around = boxes(GROUND, new double[] {30, 50, -500, 500, 300});
        flipped(around);
        assertTrue(now.cramped() && !now.arms().spread(), "no room: " + now);
        asked(around, 1, 1, 0);
        assertTrue(stands() && now.feet().along() > 100, "and it walks on: " + now);
    }

    @Test
    void aDoorwayStopsItFlyingAndLandedItWalksIn() {
        final Surroundings around = boxes(GROUND, new double[] {-900, -45, 300, 320, 300},
                new double[] {45, 900, 300, 320, 300}, new double[] {-45, 45, 300, 320, 300, 210});
        flipped(around);
        asked(around, 1, 0, 0);
        asked(around, 4, 0.2, 0);
        assertTrue(now.flying() && now.feet().along() < 300, "held before it: " + now);
        asked(around, 3, 0, -1);
        assertTrue(stands(), "down before it: " + now);
        asked(around, 3, 1, 0);
        assertTrue(now.feet().along() > 400, "in: " + now);
    }
}
