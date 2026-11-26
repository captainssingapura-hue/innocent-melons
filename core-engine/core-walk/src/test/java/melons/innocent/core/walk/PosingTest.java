package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Upright;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.tick.Ticker;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Surfaces;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the walking engine says a walker's body is doing, with every tick. Standing across a slope, each foot is
 * on its own ground, the one higher and the other lower than the walker's middle, and each says how its ground
 * faces; turned to face up the slope, both are level with its middle and the ground rises ahead of them. A foot
 * with no ground within a step bears nothing. Gathering a jump it crouches, the more the longer; let go, it is in
 * the air with the other leg leading than led before; its jets on, it is on its jets. Its posture says how it
 * goes in its own frame, and how many turns of its gait it has gone.
 */
class PosingTest {

    private final Walks walks = new Walks();
    private final Walker walker = new Walker("someone");
    private final Ticker ticker = new Ticker();
    private final Spot nowhere = new Spot(0, 0, 0);

    /** Ground rising by {@code grade} for each centimetre across, to the right; none further right than {@code to}. */
    private Under across(final double grade, final double to) {
        return (spot, reach) -> spot.across() <= to && spot.up() >= grade * spot.across()
                && spot.up() - grade * spot.across() <= reach
                ? Optional.of(new Stood("the slope", grade * spot.across(), new Spot(-grade, 1, 0).unit(), nowhere,
                        grade == 0 ? new Surfaces.Level() : new Surfaces.Slope(), new Conditions.Dry()))
                : Optional.empty();
    }

    private Walking standing(final Under under, final double yaw) {
        return new Walking(walker, new Standing(nowhere, yaw, nowhere, Optional.of("the slope"), 0), under,
                new Gravity());
    }

    private Walking after(final Walking from, final int ticks, final Wish wish) {
        Walking walking = from;
        for (int tick = 0; tick < ticks; tick++) {
            walking = walks.simulated(walking, ticker.at(tick), List.of(wish)).state();
        }
        return walking;
    }

    private Upright posture(final Walking walking) {
        return walking.standing().posture();
    }

    @Test
    void standingAcrossASlopeEachFootIsOnItsOwnGroundAndSaysHowItFaces() {
        final OnFeet on = assertInstanceOf(OnFeet.class,
                posture(after(standing(across(0.4, 1_000), 0), 1, new Wish())));
        assertEquals(-9.5, on.left().aside(), 0, "half its stance to its left");
        assertEquals(-9.5 * 0.4, on.left().rise(), 1e-9, "the lower ground");
        assertEquals(9.5 * 0.4, on.right().rise(), 1e-9, "and the higher");
        assertEquals(1, on.left().bears() * on.right().bears(), 0, "both bearing");
        assertTrue(on.right().faces().across() < 0 && on.right().faces().along() == 0,
                "the ground rises to its right: " + on.right().faces());
        assertEquals(0, on.crouch(), 0);
    }

    @Test
    void turnedToFaceUpTheSlopeBothFeetAreLevelAndTheGroundRisesAheadOfThem() {
        final OnFeet on = assertInstanceOf(OnFeet.class,
                posture(after(standing(across(0.4, 1_000), 90), 1, new Wish())));
        assertEquals(0, on.left().rise(), 1e-9);
        assertEquals(0, on.right().rise(), 1e-9);
        assertEquals(-0.4 / Math.hypot(1, 0.4), on.left().faces().along(), 1e-9, "rising ahead, in its own frame");
        assertEquals(0, on.left().faces().across(), 1e-9);
    }

    @Test
    void aFootWithNoGroundWithinAStepBearsNothing() {
        final OnFeet on = assertInstanceOf(OnFeet.class, posture(after(standing(across(0, 5), 0), 1, new Wish())));
        assertEquals(1, on.left().bears(), 0);
        assertEquals(0, on.right().bears(), 0, "its right foot is out over the edge");
        assertEquals(0, on.right().rise(), 0);
    }

    @Test
    void gatheringAJumpItCrouchesAndLetGoItIsInTheAirTheOtherLegLeadingEachTime() {
        final Walking set = after(standing(across(0, 1_000), 0), 1, new Wish());
        final Leg led = posture(set).leads();
        final Walking gathering = after(set, 42, new Wish(0, 0, 0, false, true));
        assertEquals(0.5, assertInstanceOf(OnFeet.class, posture(gathering)).crouch(), 0.02,
                "half of all its legs can give, gathered in half the time");
        assertEquals(1, ((OnFeet) posture(after(gathering, 120, new Wish(0, 0, 0, false, true)))).crouch(), 0,
                "and no further however long");
        final Walking leapt = after(gathering, 2, new Wish());
        final InTheAir in = assertInstanceOf(InTheAir.class, posture(leapt));
        assertEquals(led.other(), in.leads());
        assertTrue(in.going().up() > 0, "rising");
        final Walking down = after(leapt, 120, new Wish());
        assertEquals(led.other(), assertInstanceOf(OnFeet.class, posture(down)).leads(), "kept while on its feet");
        final Walking again = after(after(down, 10, new Wish(0, 0, 0, false, true)), 2, new Wish());
        assertEquals(led, assertInstanceOf(InTheAir.class, posture(again)).leads(), "and the first again");
    }

    @Test
    void itsPostureSaysHowItGoesInItsOwnFrameAndHowManyTurnsOfItsGaitItHasGone() {
        final Walking walked = after(standing(across(0, 100_000), 90), 240, new Wish(1, 0, 0, false, false));
        final Upright posture = posture(walked);
        assertEquals(320, posture.going().along(), 0.5, "ahead, though that is across the world");
        assertEquals(0, posture.going().across(), 1e-6);
        // a turn of its gait at its walking pace is 150 and 110 times 320 over 760 centimetres
        final double turn = 150 + 110 * 320.0 / 760;
        assertEquals(walked.standing().stride() / turn, posture.strode(), 0.2);
        assertTrue(posture.strode() > 3, "some turns in two seconds: " + posture.strode());
    }

    @Test
    void itsJetsOnItIsOnItsJets() {
        // turned on at one tick, and asked to climb from then on
        final Walking flying = after(after(standing(across(0, 1_000), 0), 1,
                new Wish(0, 0, 0, true, false, true, 1, 0)), 60, new Wish(0, 0, 0, true, false, false, 1, 0));
        final OnJets on = assertInstanceOf(OnJets.class, posture(flying));
        assertTrue(on.going().up() > 0, "climbing");
        assertTrue(on.thrust() > 0.6 && on.thrust() <= 1, "its jets working harder than to hold it: " + on.thrust());
    }
}
