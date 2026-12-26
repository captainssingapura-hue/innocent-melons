package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.tick.Ticker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What stands between two spots of a world. With nothing between, the whole way is clear. A pillar between is met
 * where the way comes to its near face, whichever way it is turned; a melon where the way comes to its rind; a
 * thing beyond the far spot, beside the way or over it is not met; and from inside a thing none of the way is
 * clear.
 */
class SightTest {

    private final Spot eye = new Spot(0, 100, 0);
    private final Spot far = new Spot(0, 100, 600);

    private State with(final Rigid rigid, final Placed placed) {
        return new State(new Ground(), new Ticker()).stood(rigid, placed);
    }

    private final Rigid pillar = new Rigid("pillar", new Box(40, 200, 40), 2_400);
    private final Rigid melon = new Rigid("melon", new Ellipsoid(36, 28, 26), 960);

    @Test
    void withNothingBetweenTheWholeWayIsClear() {
        assertEquals(1, new Sight(new State(new Ground(), new Ticker())).clear(eye, far), 0);
    }

    @Test
    void aPillarBetweenIsMetWhereTheWayComesToItsNearFace() {
        final Sight sight = new Sight(with(pillar, new Placed(new Spot(0, 100, 300))));
        assertEquals(280.0 / 600, sight.clear(eye, far), 1e-12);
        assertEquals(1 - 320.0 / 600, sight.clear(far, eye), 1e-12, "and from the other side, its other face");
    }

    @Test
    void turnedCornerOnItIsMetAtItsCorner() {
        final Sight sight = new Sight(with(pillar, new Placed(new Spot(0, 100, 300),
                new Turn(new Spot(0, 1, 0), Math.PI / 4))));
        assertEquals((300 - 20 * Math.sqrt(2)) / 600, sight.clear(eye, far), 1e-9);
    }

    @Test
    void aMelonBetweenIsMetWhereTheWayComesToItsRind() {
        final Sight sight = new Sight(with(melon, new Placed(new Spot(0, 100, 300))));
        assertEquals((300 - 13) / 600.0, sight.clear(eye, far), 1e-12, "thirteen out from its middle, along");
        assertEquals(1, sight.clear(new Spot(0, 115, 0), new Spot(0, 115, 600)), 0, "and a way over it is clear");
    }

    @Test
    void whatIsBeyondTheFarSpotOrBesideTheWayIsNotMet() {
        assertEquals(1, new Sight(with(pillar, new Placed(new Spot(0, 100, 700)))).clear(eye, far), 0);
        assertEquals(1, new Sight(with(pillar, new Placed(new Spot(60, 100, 300)))).clear(eye, far), 0);
        assertEquals(1, new Sight(with(pillar, new Placed(new Spot(0, 100, -100)))).clear(eye, far), 0,
                "nor what is behind where the way begins");
    }

    @Test
    void fromInsideAThingNoneOfTheWayIsClear() {
        assertEquals(0, new Sight(with(pillar, new Placed(new Spot(0, 100, 10)))).clear(eye, far), 0);
        assertEquals(0, new Sight(with(melon, new Placed(new Spot(0, 100, 5)))).clear(eye, far), 0);
    }
}
