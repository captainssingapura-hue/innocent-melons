package melons.innocent.core.moving;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A part that goes along a course. */
class FollowsTest {

    /** Ahead 100 while climbing 50, then to the right 100 on the level. */
    private final Freedom.Follows bent = new Freedom.Follows(List.of(new Spot(0, 0, 0), new Spot(0, 50, 100),
            new Spot(100, 50, 100)), false);

    private void same(final Spot wanted, final Spot found) {
        assertEquals(0, wanted.minus(found).length(), 1e-6, wanted + " and " + found);
    }

    @Test
    void itIsWhereItsCourseIsSoFarAlongAndStopsAtItsEnds() {
        final double leg = Math.hypot(50, 100);
        assertEquals(leg + 100, bent.length(), 1e-9);
        same(new Spot(0, 0, 0), bent.moved(0).outward(new Spot(0, 0, 0)));
        same(new Spot(0, 25, 50), bent.moved(leg / 2).outward(new Spot(0, 0, 0)));
        same(new Spot(40, 50, 100), bent.moved(leg + 40).outward(new Spot(0, 0, 0)));
        same(new Spot(100, 50, 100), bent.moved(leg + 999).outward(new Spot(0, 0, 0)));
        assertEquals(0, bent.least(), 0);
        assertEquals(leg + 100, bent.most(), 1e-9);
    }

    @Test
    void itTurnsAsItsCourseHeadsAndHangsPlumbHoweverTheCourseClimbs() {
        final double leg = Math.hypot(50, 100);
        // a spot of the part a metre ahead of where it is hung, and one a metre under it
        final Frame climbing = bent.moved(leg / 2);
        same(new Spot(0, 25, 150), climbing.outward(new Spot(0, 0, 100)));
        same(new Spot(0, -75, 50), climbing.outward(new Spot(0, -100, 0)));
        final Frame turned = bent.moved(leg + 40);
        same(new Spot(140, 50, 100), turned.outward(new Spot(0, 0, 100)));
        same(new Spot(40, -50, 100), turned.outward(new Spot(0, -100, 0)));
    }

    @Test
    void aCourseThatClosesIsGoneRoundAgainAndAgainEitherWay() {
        final Freedom.Follows round = new Freedom.Follows(List.of(new Spot(0, 0, 0), new Spot(0, 0, 100), new Spot(
                100, 0, 100), new Spot(100, 0, 0)), true);
        assertEquals(400, round.length(), 1e-9);
        same(new Spot(50, 0, 0), round.moved(350).outward(new Spot(0, 0, 0)));
        same(new Spot(0, 0, 50), round.moved(450).outward(new Spot(0, 0, 0)));
        same(new Spot(50, 0, 0), round.moved(-50).outward(new Spot(0, 0, 0)));
        assertTrue(round.most() > 1e300 && round.least() < -1e300);
    }

    @Test
    void whatItSweepsHoldsItWhereverItIs() {
        final Bounds box = new Bounds(new Spot(-20, -300, -30), new Spot(20, 10, 30));
        final Bounds swept = bent.swept(box);
        for (double far = 0; far <= bent.length(); far += 7) {
            final Bounds at = bent.moved(far).outward(box);
            assertTrue(swept.least().across() <= at.least().across() && swept.most().across() >= at.most().across()
                    && swept.least().up() <= at.least().up() && swept.most().up() >= at.most().up()
                    && swept.least().along() <= at.least().along() && swept.most().along() >= at.most().along(),
                    "so far along: " + far);
        }
    }
}
