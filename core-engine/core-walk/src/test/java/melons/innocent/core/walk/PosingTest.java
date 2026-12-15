package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Holding;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Step;
import melons.innocent.core.posture.Swinging;
import melons.innocent.core.posture.Upright;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.tick.Ticker;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Movements;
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
    /** The engine, with the core's part played for the surface a walker is stood on. */
    private final Cored cored = new Cored(walks);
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
            walking = cored.simulated(walking, ticker.at(tick), List.of(wish)).state();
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

    /** How many of {@code ticks} more of {@code wish} have both feet off the ground, each tick checked. */
    private int flights(final Walking from, final int ticks, final Wish wish) {
        Walking walking = from;
        int flights = 0;
        for (int tick = 0; tick < ticks; tick++) {
            final OnFeet was = assertInstanceOf(OnFeet.class, posture(walking));
            walking = cored.simulated(walking, ticker.at(tick), List.of(wish)).state();
            final OnFeet on = assertInstanceOf(OnFeet.class, posture(walking));
            for (final Leg leg : Leg.values()) {
                final Step before = was.tread().orElseThrow().of(leg);
                final Step now = on.tread().orElseThrow().of(leg);
                final Foot foot = leg == Leg.LEFT ? on.left() : on.right();
                if (before.down() && now.down() && before.since() == now.since()) {
                    assertEquals(0, now.at().minus(before.at()).length(), 0,
                            "a foot that bears stays on its spot of the ground: " + leg);
                    assertEquals(now.at().along() - walking.standing().feet().along(), foot.ahead(), 1e-9,
                            "and is told as far ahead of the body as that spot now is");
                }
                assertEquals(now.down() ? 1 : 0, now.down() ? foot.bears() : 0, 0);
                assertTrue(now.down() == (foot.lifted() == 0) || !now.down(), "one on the ground is not lifted");
            }
            flights += on.left().lifted() > 0 && on.right().lifted() > 0 ? 1 : 0;
        }
        return flights;
    }

    @Test
    void aFootThatBearsStaysOnItsSpotWhileTheBodyGoesOnOverItAndIsThenBroughtForward() {
        final Wish strolling = new Wish(0.5, 0, 0, false, false);
        final Walking walking = after(standing(across(0, 100_000), 0), 240, strolling);
        assertEquals(0, flights(walking, 480, strolling), "walking, a foot is always on the ground");
        final OnFeet on = assertInstanceOf(OnFeet.class, posture(after(walking, 480, strolling)));
        assertTrue(on.going().along() > 100 && on.going().along() < 210, "a walk: " + on.going().along());
        double furthest = 0;
        double hindmost = 0;
        Walking going = walking;
        for (int tick = 0; tick < 480; tick++) {
            going = cored.simulated(going, ticker.at(tick), List.of(strolling)).state();
            final OnFeet now = (OnFeet) posture(going);
            furthest = Math.max(furthest, now.left().bears() == 1 ? now.left().ahead() : 0);
            hindmost = Math.min(hindmost, now.left().bears() == 1 ? now.left().ahead() : 0);
        }
        assertTrue(furthest > 15 && hindmost < -15, "set down ahead and left behind: " + furthest + ", " + hindmost);
        assertEquals(furthest, -hindmost, 6, "by as much");
    }

    @Test
    void atARunBothFeetAreOffTheGroundBetweenStrides() {
        final Wish running = new Wish(1, 0, 0, true, false);
        final Walking walking = after(standing(across(0, 100_000), 0), 240, running);
        assertTrue(flights(walking, 480, running) > 60, "a run has its flights");
    }

    @Test
    void comeToAStandItsFeetAreBroughtAbreastAFootAtATimeAndThenStayThere() {
        final Walking stopped = after(after(standing(across(0, 100_000), 0), 240, new Wish(1, 0, 0, true, false)),
                360, new Wish());
        final OnFeet on = assertInstanceOf(OnFeet.class, posture(stopped));
        assertEquals(0, on.left().lifted() + on.right().lifted(), 0, "both down");
        assertEquals(0, on.left().ahead(), 7.7, "abreast, as near as a standing foot need be");
        assertEquals(0, on.right().ahead(), 7.7);
        assertEquals(-9.5, on.left().aside(), 7.7);
        assertEquals(on.strode(), ((OnFeet) posture(after(stopped, 120, new Wish()))).strode(), 1e-6,
                "and its gait is carried no further");
    }

    @Test
    void turningWhereItStandsItStepsRoundAndItsFeetFollowIt() {
        final Walking turned = after(after(standing(across(0, 100_000), 0), 240, new Wish(0, 0, 1, false, false)),
                240, new Wish());
        assertTrue(Math.abs(turned.standing().yaw()) > 45, "it has turned: " + turned.standing().yaw());
        final OnFeet on = assertInstanceOf(OnFeet.class, posture(turned));
        assertEquals(0, on.left().lifted() + on.right().lifted(), 0);
        assertEquals(-9.5, on.left().aside(), 7.7, "its left foot on its left again, in its own frame");
        assertEquals(9.5, on.right().aside(), 7.7);
        assertTrue(on.strode() > 0.4, "by steps taken where it stood: " + on.strode());
    }

    @Test
    void goingAsideItsFeetAreSetDownAcrossItAndNotAhead() {
        final Walking aside = after(standing(across(0, 100_000), 0), 200, new Wish(0, 1, 0, false, false));
        final OnFeet on = assertInstanceOf(OnFeet.class, posture(aside));
        assertEquals(0, on.left().ahead(), 1e-6, "going to its right its feet go across it, not ahead");
        assertTrue(on.going().across() > 100 && Math.abs(on.going().along()) < 1e-6);
    }

    @Test
    void aHandIsHeldByWhicheverMovementWantsItMostAndATieGoesToTheLaterWithAWarning() {
        final Under level = across(0, 100_000);
        final Hands free = after(standing(level, 0), 2, new Wish()).standing().hands();
        assertEquals(new Hands(), free, "nothing held: both arms swing with the walk");
        final Walker armed = walker.holding(List.of(new Movements.GenericOneHanded()));
        final Hands sword = cored.simulated(new Walking(armed, new Standing(nowhere, 0), level, new Gravity()),
                ticker.at(0), List.of(new Wish())).state().standing().hands();
        assertInstanceOf(Swinging.class, sword.left(), "a sword has one hand, and the other arm still swings");
        assertEquals(new Holding(new Spot(22, -42, 24)), sword.right(),
                "held as any hold is, found at the generic above a one-handed hold");
        assertEquals(List.of(), sword.warned());
        final Hands both = cored.simulated(new Walking(walker.holding(List.of(new Movements.GenericOneHanded(),
                        new Movements.GenericCarry())), new Standing(nowhere, 0), level, new Gravity()),
                ticker.at(0), List.of(new Wish())).state().standing().hands();
        assertEquals(new Holding(new Spot(-16, -46, 42)), both.left());
        assertEquals(new Holding(new Spot(16, -46, 42)), both.right(), "the melon, taken up later, has it");
        assertEquals(List.of("generic-one-handed and generic-carry both want its right hand: generic-carry, "
                + "asked later, has it"), both.warned());
        final Hands aimed = cored.simulated(new Walking(walker.holding(List.of(new Movements.GenericAim())),
                        new Standing(nowhere, 0), level, new Gravity()), ticker.at(0), List.of(new Wish()))
                .state().standing().hands();
        assertEquals(new Hands(), aimed, "a kind nobody has said anything of offers nothing");
    }

    @Test
    void onSomethingThatIsItselfGoingItStandsStill() {
        final Spot carried = new Spot(0, 0, 500);
        final Under wagon = (spot, reach) -> spot.up() >= 0 && spot.up() <= reach
                ? Optional.of(new Stood("the wagon", 0, new Spot(0, 1, 0), carried, new Surfaces.Level(),
                        new Conditions.Dry())) : Optional.empty();
        final Walking riding = after(new Walking(walker, new Standing(nowhere, 0, carried,
                Optional.of("the wagon"), 0), wagon, new Gravity()), 120, new Wish());
        final OnFeet on = assertInstanceOf(OnFeet.class, posture(riding));
        assertEquals(0, on.going().length(), 1e-6, "against the wagon it goes nowhere");
        assertEquals(0, on.pace(), 1e-9);
        assertEquals(0, on.left().ahead(), 1e-6, "and its feet are abreast");
        assertEquals(0, on.strode(), 1e-9);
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
