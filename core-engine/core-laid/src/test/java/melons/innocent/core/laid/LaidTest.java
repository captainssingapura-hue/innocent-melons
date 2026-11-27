package melons.innocent.core.laid;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Topped;
import melons.innocent.core.rest.Within;
import melons.innocent.core.sheet.Round;
import melons.innocent.core.sheet.Straight;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A solid laid along a line answers what any shape is asked, from its line. Along a straight line that climbs, a
 * ramp: a spot in it is so far in by the shortest way out, through its top, its side, its underside or its end;
 * its surface under a spot is its top there, facing as the ramp climbs. Along a line that goes round and climbs,
 * a spiral in one piece: a spot between two turns is in neither; the surface under a spot is the turn nearest
 * under it, whichever turn that is; and it faces as the spiral climbs there, more steeply nearer its middle.
 * Crowned, its top is higher along its middle. On a foot, it is solid down to the foot's level.
 */
class LaidTest {

    private final Spot down = new Spot(0, -1, 0);
    /** A ramp ten metres long climbing 6%, heading along, four metres wide and thirty centimetres deep. */
    private final Laid ramp = new Laid(new Straight(new Spot(0, 0, 0), 0, 1_000, 0.06), 0, 1_000, -200, 200, -30, 0);
    /** A spiral ten metres out, turning right, three turns climbing four metres each, six metres wide. */
    private final Laid spiral = new Laid(new Round(new Spot(0, 0, 0), 1_000, 0, 3, 400), 0,
            3 * 2 * Math.PI * 1_000, -300, 300, -40, 0);

    @Test
    void aSpotInARampIsSoFarInByTheShortestWayOut() {
        // half way along, its top thirty centimetres up
        final Within top = ramp.within(new Spot(0, 25, 500)).orElseThrow();
        assertEquals(5 / Math.hypot(1, 0.06), top.deep(), 1e-9, "five under its top, measured square to it");
        assertEquals(0, top.out().minus(new Spot(0, 1, -0.06).unit()).length(), 1e-12, "out as its top faces");
        assertEquals(0, ramp.within(new Spot(0, 3, 500)).orElseThrow().out().plus(new Spot(0, 1, -0.06).unit())
                .length(), 1e-12, "out under it, square to its underside, which lies as its top does");
        final Within side = ramp.within(new Spot(197, 15, 500)).orElseThrow();
        assertEquals(3, side.deep(), 1e-9);
        assertEquals(1, side.out().across(), 1e-12, "out through its right side");
        assertEquals(-1, ramp.within(new Spot(0, -12, 4)).orElseThrow().out().along(), 1e-12, "out by its foot");
        assertTrue(ramp.within(new Spot(0, 31, 500)).isEmpty(), "over it");
        assertTrue(ramp.within(new Spot(201, 15, 500)).isEmpty(), "beside it");
        assertTrue(ramp.within(new Spot(0, 30, 1_001)).isEmpty(), "beyond its end");
    }

    @Test
    void aRampsSurfaceUnderASpotIsItsTopThereFacingAsItClimbs() {
        final Topped top = ramp.under(new Spot(120, 100, 500), down, 100).orElseThrow();
        assertEquals(30, top.at().up(), 1e-9);
        assertEquals(70, top.below(), 1e-9);
        assertEquals(80, top.within(), 1e-9, "eighty from its nearer side");
        assertEquals(0.06, -top.faces().along() / top.faces().up(), 1e-12, "climbing six in a hundred");
        assertTrue(ramp.under(new Spot(120, 100, 500), down, 50).isEmpty(), "further under than reached");
        assertTrue(ramp.under(new Spot(120, 20, 500), down, 100).isEmpty(), "the spot is under its top");
    }

    @Test
    void aSpiralIsOnePieceAndASpotBetweenTwoTurnsIsInNeither() {
        // a quarter of the way round each turn it is a metre, five and nine metres up
        final Spot quarter = new Spot(1_000, 0, 0);
        assertTrue(spiral.within(new Spot(1_000, 95, 0)).isPresent(), "in its first turn");
        assertTrue(spiral.within(new Spot(1_000, 300, 0)).isEmpty(), "between the first turn and the second");
        assertTrue(spiral.within(new Spot(1_000, 480, 0)).isPresent(), "in its second");
        assertEquals(100, spiral.under(new Spot(quarter.across(), 250, 0), down, 400).orElseThrow().at().up(),
                1e-6, "from between them, the first turn is under it");
        assertEquals(500, spiral.under(new Spot(quarter.across(), 600, 0), down, 400).orElseThrow().at().up(),
                1e-6, "from over the second, the second");
        assertEquals(900, spiral.under(new Spot(quarter.across(), 1_000, 0), down, 400).orElseThrow().at().up(),
                1e-6, "and the third");
        assertTrue(spiral.under(new Spot(quarter.across(), 50, 0), down, 400).isEmpty(), "nothing under its first");
        assertTrue(spiral.under(new Spot(0, 2_000, 0), down, 4_000).isEmpty(), "nothing at its middle");
    }

    @Test
    void aSpiralFacesAsItClimbsAndMoreSteeplyNearerItsMiddle() {
        final double middle = 400 / (2 * Math.PI * 1_000);
        final Topped on = spiral.under(new Spot(1_000, 200, 0), down, 400).orElseThrow();
        assertEquals(middle, Math.hypot(on.faces().across(), on.faces().along()) / on.faces().up(), 1e-9);
        // a quarter round, it heads back toward the start: climbing as along falls
        assertTrue(on.faces().along() > 0 && Math.abs(on.faces().across()) < 1e-9, "facing back down its climb");
        final Topped inner = spiral.under(new Spot(750, 200, 0), down, 400).orElseThrow();
        assertEquals(400 / (2 * Math.PI * 750), Math.hypot(inner.faces().across(), inner.faces().along())
                / inner.faces().up(), 1e-9, "steeper on its inside, where a turn is shorter");
        assertEquals(50, inner.within(), 1e-9, "fifty from its inner edge");
    }

    @Test
    void crownedItsTopIsHigherAlongItsMiddleAndOnAFootItIsSolidToTheFoot() {
        final Laid road = ramp.crowned(8);
        assertEquals(38, road.under(new Spot(0, 100, 500), down, 100).orElseThrow().at().up(), 1e-9);
        assertEquals(34, road.under(new Spot(100, 100, 500), down, 100).orElseThrow().at().up(), 1e-9);
        assertEquals(30, road.under(new Spot(200, 100, 500), down, 100).orElseThrow().at().up(), 1e-9);
        final Laid solid = ramp.footed(0);
        assertTrue(ramp.within(new Spot(0, 10, 900)).isEmpty(), "under a ramp that is a slab");
        assertTrue(solid.within(new Spot(0, 10, 900)).isPresent(), "in one that is solid to the ground");
    }

    @Test
    void askedWhetherASpotIsNearItNeverSaysNoOfOneThatIsInItAndSaysNoOfMostThatAreNot() {
        final java.util.Random chance = new java.util.Random(7);
        int in = 0;
        int far = 0;
        for (int tried = 0; tried < 40_000; tried++) {
            final Spot spot = new Spot(chance.nextDouble(-1_500, 1_500), chance.nextDouble(-100, 1_200),
                    chance.nextDouble(-1_500, 1_500));
            for (final Laid laid : new Laid[] {ramp, spiral, ramp.footed(0)}) {
                if (laid.within(spot).isPresent()) {
                    in++;
                    assertTrue(laid.near(spot, 0), "in it, so near it: " + spot);
                }
                // a spot within reach of one that is in it is near it too
                final Spot beside = spot.plus(new Spot(chance.nextDouble(-60, 60), chance.nextDouble(-60, 60),
                        chance.nextDouble(-60, 60)));
                if (laid.within(beside).isPresent()) {
                    assertTrue(laid.near(spot, 110), "within reach of a spot in it: " + spot + ", " + beside);
                }
                far += laid.near(spot, 110) ? 0 : 1;
            }
        }
        assertTrue(in > 500, "many of the spots tried were in one: " + in);
        // the spiral fills its square of ground only along its ring, and is asked of its line, not its square
        assertTrue(far > 60_000, "and most were near none: " + far);
        assertTrue(!spiral.near(new Spot(0, 300, 0), 110), "its own middle is nowhere near its deck");
    }

    @Test
    void howFarItReachesIsFoundOnceAndCoversAllOfIt() {
        assertTrue(ramp.reaches() >= Math.hypot(200, Math.hypot(1_000, 60)), "its far corner: " + ramp.reaches());
        assertTrue(ramp.reaches() < 1_100);
        assertTrue(spiral.reaches() >= Math.hypot(1_300, 1_200) && spiral.reaches() < 2_000, "" + spiral.reaches());
    }
}
