package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.step.Explaining;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Surfaces;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The jump by itself, with nothing else of the walking engine round it. A jump is gathered while it is asked and
 * let go when it is asked no longer; let go at once it is a hop with a share of what the legs can give, and
 * gathered for a while it has all of it, and no more however long. A jump spends exactly what it has: standing
 * still and asked nowhere, all of it goes upward; standing still and asked ahead, half goes ahead and half upward,
 * so it rises half as high; already going as it is asked, it lacks nothing along the ground and all of it goes
 * upward, on top of the going it had; and what goes along the ground is never more than half. Off something that is
 * going, it keeps that thing's way.
 */
class LeapTest {

    private final Walker walker = new Walker("someone");
    private final Spot nowhere = new Spot(0, 0, 0);
    private final Leap leap = new Leap(new Saying(new Explaining(true)));
    private final double budget = 300.0 * 300 / 2;
    private final Wish up = new Wish();

    private Stood on(final Spot going) {
        return new Stood("the ground", 0, new Spot(0, 1, 0), going, new Surfaces.Level(), new Conditions.Dry());
    }

    private Walking walking(final Spot going, final double gathered) {
        return new Walking(walker, new Standing(nowhere, 0, going, Optional.of("the ground"), 0)
                .gathering(gathered), (spot, reach) -> Optional.empty(), new Gravity());
    }

    /** The walker as it leaves the ground, fully gathered, going so before and asked as {@code wish} says. */
    private Out leapt(final Spot going, final Wish wish, final Spot under) {
        return leap.stepped(walking(going, 0.7), wish, on(under), 0);
    }

    /** What the push gave, to each kilogram: half the square of the going it added, against what it stood on. */
    private double spent(final Out out, final Spot before) {
        final Spot added = out.next().going().minus(before);
        return added.dot(added) / 2;
    }

    @Test
    void aJumpIsGatheredWhileItIsAskedAndLetGoWhenItIsAskedNoLonger() {
        final Standing standing = walking(nowhere, 0).standing();
        final Wish asked = new Wish(0, 0, 0, false, true);
        assertFalse(leap.lets(standing, asked), "asked, and not yet gathered: nothing to let go");
        assertFalse(leap.lets(standing, up), "nor where no jump was asked");
        final Out gathering = leap.gathering(new Out(standing, Stride.Unsaid.UNSAID, Optional.empty()), standing,
                0.25);
        assertEquals(0.25, gathering.next().gathered(), 0);
        assertFalse(leap.lets(gathering.next(), asked), "still asked: still gathering");
        assertTrue(leap.lets(gathering.next(), up), "asked no longer: it leaps");
    }

    @Test
    void letGoAtOnceItIsAHopAndGatheredForAWhileItHasAllTheLegsCanGiveAndNoMore() {
        assertEquals(0.4, leap.share(0), 0);
        assertEquals(0.7, leap.share(0.35), 1e-12, "half way there");
        assertEquals(1, leap.share(0.7), 0);
        assertEquals(1, leap.share(5), 0, "and no more, however long");
        final Out hop = leap.stepped(walking(nowhere, 1.0 / 120), up, on(nowhere), 0);
        final double share = leap.share(1.0 / 120);
        assertEquals(300 * Math.sqrt(share), hop.next().going().up(), 1e-9);
        assertEquals(share * budget, spent(hop, nowhere), 1e-6, "a hop spends exactly its share");
        assertEquals(0, hop.next().gathered(), 0, "and having leapt, it has nothing gathered");
    }

    @Test
    void standingStillAndAskedNowhereAllOfItGoesUpward() {
        final Out out = leapt(nowhere, up, nowhere);
        assertEquals(0, out.next().going().minus(new Spot(0, 300, 0)).length(), 1e-9);
        assertFalse(out.next().afoot(), "off the ground");
        assertEquals(new Stride.Jumped("the ground", 1, budget, nowhere, 300), out.why());
    }

    @Test
    void standingStillAndAskedAheadItSharesItAndRisesHalfAsHigh() {
        final Out out = leapt(nowhere, new Wish(1, 0, 0, true, false), nowhere);
        final double each = 300 / Math.sqrt(2);
        assertEquals(each, out.next().going().along(), 1e-9, "half the budget ahead");
        assertEquals(each, out.next().going().up(), 1e-9, "and half upward");
        assertEquals(budget, spent(out, nowhere), 1e-6);
        assertEquals(0.5, (each * each) / (300.0 * 300), 1e-12, "so it rises half as high as straight up");
    }

    @Test
    void alreadyGoingAsItIsAskedItLacksNothingAlongTheGroundAndAllGoesUpward() {
        final Spot running = new Spot(0, 0, 760);
        final Out out = leapt(running, new Wish(1, 0, 0, true, false), nowhere);
        assertEquals(760, out.next().going().along(), 1e-9, "the going it had, which carries it far");
        assertEquals(300, out.next().going().up(), 1e-9, "and the whole push upward");
        assertEquals(budget, spent(out, running), 1e-6);
    }

    @Test
    void whatGoesAlongTheGroundIsNeverMoreThanHalfAndEveryJumpSpendsExactlyWhatItHas() {
        for (final double gathered : new double[] {0, 0.3, 0.7}) {
            final double has = leap.share(gathered) * budget;
            final double most = Math.sqrt(has);
            for (final Spot going : new Spot[] {nowhere, new Spot(0, 0, 320), new Spot(200, 0, -100)}) {
                for (final Wish wish : new Wish[] {new Wish(1, 0, 0, true, false), new Wish(-1, 0, 0, false, false),
                        new Wish(0, 1, 0, true, false), new Wish(1, -1, 0, false, false)}) {
                    final Out out = leap.stepped(walking(going, gathered), wish, on(nowhere), 0);
                    final Spot added = out.next().going().minus(going);
                    assertTrue(Math.hypot(added.across(), added.along()) <= most + 1e-9, "at most half, along");
                    assertTrue(added.up() >= most - 1e-9, "and at least half upward");
                    assertEquals(has, spent(out, going), 1e-6, "all of it spent, and no more");
                }
            }
        }
    }

    @Test
    void walkingAndAskedToRunItPushesAheadByWhatItMayAndRisesLess() {
        final Out out = leapt(new Spot(0, 0, 320), new Wish(1, 0, 0, true, false), nowhere);
        assertEquals(320 + 300 / Math.sqrt(2), out.next().going().along(), 1e-9);
        assertEquals(300 / Math.sqrt(2), out.next().going().up(), 1e-9);
    }

    @Test
    void offSomethingThatIsGoingItKeepsThatThingsWay() {
        final Spot wagon = new Spot(500, 0, 0);
        final Out out = leapt(wagon, up, wagon);
        assertEquals(0, out.next().going().minus(new Spot(500, 300, 0)).length(), 1e-9,
                "standing on it, straight up against it, and along with it over the ground");
    }

    @Test
    void offASlopeItWasGoingUpOrDownItKeepsHowFastItWasRisingOrFallingWithIt() {
        final Stood slope = new Stood("the ground", 0, new Spot(0, 1, -0.5).unit(), nowhere, new Surfaces.Slope(),
                new Conditions.Dry());
        assertEquals(300 + 200, leap.stepped(walking(new Spot(0, 0, 400), 0.7), up, slope, 0).next().going().up(),
                1e-9, "up a slope of one in two at four metres a second, it was rising at two");
        assertEquals(300 - 200, leap.stepped(walking(new Spot(0, 0, -400), 0.7), up, slope, 0).next().going().up(),
                1e-9, "and down it, falling at two");
        assertEquals(300, leap.stepped(walking(nowhere, 0.7), up, slope, 0).next().going().up(), 1e-9,
                "standing on it, as off level ground");
        assertEquals(300, leap.stepped(walking(new Spot(400, 0, 0), 0.7), up, slope, 0).next().going().up(), 1e-9,
                "and so going across it");
    }
}
