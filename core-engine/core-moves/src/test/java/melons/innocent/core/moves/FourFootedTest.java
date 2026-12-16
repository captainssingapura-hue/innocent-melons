package melons.innocent.core.moves;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Pieces;
import melons.innocent.core.subworld.Topside;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.SubWorlds;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A long body on two pairs of feet, among boxes, with nothing else round it. */
class FourFootedTest {

    private static final double TICK = 1.0 / 120;
    private final Long body = new Long(1);
    private final FourFooted engine = new FourFooted(body, 981);

    /** Boxes, each from so far across and along to so far, and how high. */
    private Surroundings boxes(final double[]... boxes) {
        final List<Walkable> surfaces = new ArrayList<>();
        final List<Solid> solids = new ArrayList<>();
        for (final double[] box : boxes) {
            final Pieces pieces = new Pieces(List.of(new Bounds(new Spot(box[0], 0, box[2]),
                    new Spot(box[1], box[4], box[3]))));
            surfaces.add(new Topside("box " + surfaces.size(), new SubWorlds.GenericBuilding(), pieces, 1));
            solids.add(new Solid(pieces, Optional.empty()));
        }
        return new Surroundings(surfaces, solids);
    }

    private OnFours standing(final double along, final double high) {
        return new OnFours(new Spot(0, high, along), 0, new Spot(0, 0, 0), new Pair(high, 0), new Pair(high, 0));
    }

    @Test
    void overAGapItsFrontGoesFirstAndItsRearWhenItComesThere() {
        final Surroundings around = boxes(new double[] {-150, 150, -200, 100, 300}, new double[] {-150, 150, 130, 600,
                300});
        OnFours now = standing(0, 300);
        boolean front = false;
        boolean rear = false;
        for (int tick = 0; tick < 240; tick++) {
            now = engine.stepped(now, new Spot(0, 0, 200), 0, around, TICK);
            front = front || now.front().rest() != 0;
            assertTrue(now.front().rest() == 0 || now.rear().rest() == 0, "one pair at a time over it");
            rear = rear || now.rear().rest() != 0;
            assertEquals(300, now.middle().up(), 1e-6);
        }
        assertTrue(front && rear && now.middle().along() > 300, "both went over it: " + now);
    }

    @Test
    void offAnEdgeItsFrontGoesOutThenItTipsAndFallsAndComesDownOnItsFeet() {
        final Surroundings around = boxes(new double[] {-150, 150, -200, 100, 300}, new double[] {-300, 300, -900, 900,
                0.1});
        OnFours now = standing(0, 300);
        boolean hung = false;
        boolean tipped = false;
        for (int tick = 0; tick < 480; tick++) {
            now = engine.stepped(now, new Spot(0, 0, 200), 0, around, TICK);
            hung = hung || now.front().is() == Pair.Is.HANGING;
            tipped = tipped || now.front().falling() && now.rear().held();
        }
        assertTrue(hung && tipped, "out first, and then down");
        assertTrue(now.front().held() && now.rear().held() && now.middle().up() < 1, "down: " + now);
    }

    @Test
    void itStandsBeforeAGapItWouldOnlyWedgeItsNoseIn() {
        final Surroundings around = boxes(new double[] {-150, 150, -200, 100, 300}, new double[] {-150, 150, 170, 600,
                300});
        OnFours now = standing(0, 300);
        for (int tick = 0; tick < 240; tick++) {
            now = engine.stepped(now, new Spot(0, 0, 350), 0, around, TICK);
        }
        assertEquals(100, now.middle().along() + body.span() / 2, 4, "its front feet at the edge");
    }

    @Test
    void itTiltsUpAStepFrontFirst() {
        final Surroundings around = boxes(new double[] {-150, 150, -200, 100, 50},
                new double[] {-150, 150, 100, 600, 70});
        OnFours now = standing(0, 50);
        boolean tilted = false;
        for (int tick = 0; tick < 240; tick++) {
            now = engine.stepped(now, new Spot(0, 0, 200), 0, around, TICK);
            tilted = tilted || now.front().high() == 70 && now.rear().high() == 50;
        }
        assertTrue(tilted, "its front was up before its rear");
        assertEquals(70, now.rear().high());
    }

    @Test
    void itDoesNotTurnItsRearOffWhatItStandsOnNorIntoAWall() {
        final OnFours plank = standing(0, 300);
        assertEquals(0, engine.stepped(plank, new Spot(0, 0, 0), 60, boxes(new double[] {-20, 20, -300, 300, 300}),
                TICK).yaw(), "across a narrow plank there is nothing for either pair");
        final Surroundings walled = boxes(new double[] {-300, 300, -300, 300, 50}, new double[] {30, 60, -300, 300,
                250});
        assertEquals(0, engine.stepped(standing(0, 50), new Spot(0, 0, 0), 90, walled, TICK).yaw());
    }

    /** On a stair's half landing, hardly deeper than it is long and nearer the one wall than the other. */
    @Test
    void betweenTwoWallsItTurnsRoundPutOffTheNearerOfThem() {
        final Surroundings around = boxes(new double[] {-300, 300, -60, 60, 0.1}, new double[] {-300, 300, -80, -60,
                200}, new double[] {-300, 300, 60, 80, 200});
        OnFours now = standing(-8, 0.1);
        for (int tick = 0; tick < 45; tick++) {
            now = engine.stepped(now, new Spot(0, 0, 0), 4, around, TICK);
        }
        assertEquals(180, now.yaw(), 1e-9, "turned all the way round: " + now);
        assertTrue(now.front().held() && now.rear().held() && Math.abs(now.middle().along()) < 15, "" + now);
    }

    @Test
    void aFootStaysWhereItIsSetTillItIsLifted() {
        final Surroundings around = boxes(new double[] {-150, 150, -200, 900, 50});
        final Trot trot = new Trot(body, around);
        OnFours now = standing(0, 50);
        Paws paws = trot.set(now);
        for (int tick = 0; tick < 360; tick++) {
            now = engine.stepped(now, new Spot(0, 0, 200), 0, around, TICK);
            final Paws next = trot.stepped(paws, now, TICK);
            for (int foot = 0; foot < 4; foot++) {
                final Paws.Paw was = paws.feet().get(foot);
                final Paws.Paw is = next.feet().get(foot);
                assertTrue(!was.down() || !is.down() || was.at().equals(is.at()), "down, it does not slide");
            }
            assertTrue(next.feet().stream().filter(Paws.Paw::down).count() >= 2, "two feet are always down");
            paws = next;
        }
        assertTrue(now.middle().along() > 500);
    }
}
