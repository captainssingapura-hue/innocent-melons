package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Holding;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Swinging;
import melons.innocent.core.posture.Upright;
import melons.innocent.physics.existences.BodyPlans;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The bot as an avatar of the humanoid plan: a figure the core's walking engine can walk. It says its sizes, the
 * man's and the woman's each their own; and it holds every posture of the plan, from the posture alone. On its
 * feet, each leg reaches for where its foot is said to be: on its own ground, ahead of it or behind, or lifted;
 * each sole that bears lies as its ground faces; with one foot far ahead and one far behind it comes down between
 * them; its arms swing against its legs; and crouched, the whole of it is lower. In the air the leg the posture
 * says leads is the one raised; and on its jets their flames are lit. The same posture gives the same parts.
 */
class AvatarTest {

    private final Avatar<BodyPlans.TwoLegged, Biped, Upright> man = new Bot();
    private final Spot nowhere = new Spot(0, 0, 0);
    private final Spot up = new Spot(0, 1, 0);

    private OnFeet standing(final Foot left, final Foot right, final double crouch) {
        return new OnFeet(left, right, nowhere, 0, 0, crouch, Leg.LEFT);
    }

    /** A foot that bears on level ground so far ahead and aside. */
    private Foot level(final double ahead, final double aside) {
        return new Foot(1, ahead, aside, 0, 0, up);
    }

    /** Where a spot of the last part of {@code limb} is, the spot said in the part's own unit box. */
    private Mat4 at(final List<Courier.Placed> held, final Limb limb, final Vec3 spot) {
        final List<Courier.Piece> pieces = new Bot().pieces();
        for (int part = pieces.size() - 1; part >= 0; part--) {
            if (pieces.get(part).limb() == limb) {
                return held.get(part).stands().times(new Mat4(spot));
            }
        }
        throw new IllegalArgumentException("no part of " + limb);
    }

    private double high(final List<Courier.Placed> held, final Limb limb, final Vec3 spot) {
        return at(held, limb, spot).at(1, 3);
    }

    private double high(final List<Courier.Placed> held, final Limb limb) {
        return high(held, limb, new Vec3(0, 0, 0));
    }

    private double ahead(final List<Courier.Placed> held, final Limb limb) {
        return at(held, limb, new Vec3(0, 0, 0)).at(2, 3);
    }

    @Test
    void itSaysItsSizesTheMansAndTheWomansEachTheirOwn() {
        assertEquals(new Biped(), man.sizes(), "a man of 1.88 m, as the walking engine's own walker is");
        final Biped woman = new Bot(Build.WOMAN).sizes();
        assertEquals(170, woman.tall(), 0);
        assertEquals(2 * 10.5 * 170 / 188, woman.stance(), 1e-9, "her hips are wider set");
        assertEquals(95.0 * 170 / 188, woman.hips(), 1e-9);
    }

    @Test
    void onLevelGroundItStandsWithBothSolesOnItAndTheSamePostureGivesTheSameParts() {
        final List<Courier.Placed> held = man.held(standing(level(0, -9.5), level(0, 9.5), 0));
        assertEquals(high(held, Limb.LEFT_FOOT), high(held, Limb.RIGHT_FOOT), 1e-9);
        assertEquals(3.5, high(held, Limb.LEFT_FOOT), 0.2, "its feet's middles a little over the ground");
        assertTrue(high(held, Limb.HEAD) > 150, "and its head up");
        final List<Courier.Placed> again = man.held(standing(level(0, -9.5), level(0, 9.5), 0));
        for (final Limb limb : Limb.values()) {
            assertEquals(high(held, limb), high(again, limb), 0, "the same again: " + limb);
        }
    }

    @Test
    void acrossASlopeEachFootIsOnItsOwnGroundAndItsRightEdgeIsUpWhereTheGroundRisesToTheRight() {
        final Spot faces = new Spot(-0.4, 1, 0).unit();
        final List<Courier.Placed> held = man.held(standing(new Foot(1, 0, -9.5, -3.8, 0, faces),
                new Foot(1, 0, 9.5, 3.8, 0, faces), 0));
        assertEquals(7.6, high(held, Limb.RIGHT_FOOT) - high(held, Limb.LEFT_FOOT), 0.3,
                "the right foot as much higher as its ground is");
        assertEquals(-3.8 + 3.5, high(held, Limb.LEFT_FOOT), 0.6, "and the left on the lower ground");
        assertTrue(high(held, Limb.RIGHT_FOOT, new Vec3(0.5, 0, 0)) - high(held, Limb.RIGHT_FOOT,
                new Vec3(-0.5, 0, 0)) > 2, "its sole lying as the ground does, its right edge up");
    }

    @Test
    void facingUpASlopeItsToesAreUp() {
        final Spot faces = new Spot(0, 1, -0.3).unit();
        final List<Courier.Placed> held = man.held(standing(new Foot(1, 0, -9.5, 0, 0, faces),
                new Foot(1, 0, 9.5, 0, 0, faces), 0));
        final double toe = high(held, Limb.LEFT_FOOT, new Vec3(0, 0, 0.5));
        final double heel = high(held, Limb.LEFT_FOOT, new Vec3(0, 0, -0.5));
        assertEquals(26 * 0.3 / Math.hypot(1, 0.3), toe - heel, 0.5, "its sole as steep as the ground");
    }

    @Test
    void eachLegReachesForWhereItsFootIsAndItComesDownBetweenFeetFarApart() {
        final List<Courier.Placed> upright = man.held(standing(level(0, -9.5), level(0, 9.5), 0));
        final List<Courier.Placed> striding = man.held(new OnFeet(level(40, -9.5), level(-40, 9.5),
                new Spot(0, 0, 320), 0, 0.42, 0, Leg.LEFT));
        assertEquals(80, ahead(striding, Limb.LEFT_FOOT) - ahead(striding, Limb.RIGHT_FOOT), 4,
                "its left foot as far ahead of its right as the posture has them");
        assertEquals(high(striding, Limb.LEFT_FOOT), high(striding, Limb.RIGHT_FOOT), 0.5, "both on the ground");
        assertEquals(3.5, high(striding, Limb.LEFT_FOOT), 0.5);
        final double down = high(upright, Limb.HEAD) - high(striding, Limb.HEAD);
        assertTrue(down > 5 && down < 14, "come down between them, as far as its legs' reach needs: " + down);
        assertTrue(ahead(striding, Limb.LEFT_FOREARM) < ahead(striding, Limb.RIGHT_FOREARM),
                "and its arms swing against its legs: the left arm back as the left foot is ahead");
    }

    @Test
    void aFootThatIsLiftedIsOverItsGroundItsKneeBent() {
        final List<Courier.Placed> held = man.held(new OnFeet(level(0, -9.5),
                new Foot(0, 0, 9.5, 0, 14, up), new Spot(0, 0, 320), 0.75, 0.42, 0, Leg.LEFT));
        assertTrue(high(held, Limb.RIGHT_FOOT) - high(held, Limb.LEFT_FOOT) > 9, "the lifted foot well clear");
        assertEquals(3.5, high(held, Limb.LEFT_FOOT), 0.5, "the other bearing it on the ground");
    }

    @Test
    void crouchedTheWholeOfItIsLowerAndItsFeetStayOnTheGround() {
        final List<Courier.Placed> upright = man.held(standing(level(0, -9.5), level(0, 9.5), 0));
        final List<Courier.Placed> crouched = man.held(standing(level(0, -9.5), level(0, 9.5), 1));
        assertEquals(22, high(upright, Limb.HEAD) - high(crouched, Limb.HEAD), 1.5);
        assertEquals(high(upright, Limb.LEFT_FOOT), high(crouched, Limb.LEFT_FOOT), 0.6);
    }

    @Test
    void inTheAirTheLegThePostureSaysLeadsIsTheOneRaisedAndOnItsJetsTheirFlamesAreLit() {
        final Spot rising = new Spot(0, 250, 300);
        final List<Courier.Placed> left = man.held(new InTheAir(rising, nowhere, 0, Leg.LEFT));
        final List<Courier.Placed> right = man.held(new InTheAir(rising, nowhere, 0, Leg.RIGHT));
        assertTrue(high(left, Limb.LEFT_FOOT) > high(left, Limb.RIGHT_FOOT) + 5, "its left knee raised");
        assertTrue(high(right, Limb.RIGHT_FOOT) > high(right, Limb.LEFT_FOOT) + 5, "or its right");
        assertEquals(high(left, Limb.LEFT_FOOT), high(right, Limb.RIGHT_FOOT), 1e-9, "the two changed about");
        final List<Courier.Placed> jetted = man.held(new OnJets(new Spot(0, 100, 0), 0.8, 0, Leg.LEFT));
        assertTrue(jetted.size() > left.size(), "two flames more than with its jets off");
    }

    @Test
    void aHandThatIsHeldIsBroughtWhereItIsHeldAndTheOtherArmStillSwings() {
        final Bot bot = new Bot();
        final OnFeet striding = new OnFeet(level(30, -9.5), level(-30, 9.5), new Spot(0, 0, 320), 0, 0.42, 0,
                Leg.LEFT);
        final Hands sword = new Hands(new Swinging(), new Holding(new Spot(22, -42, 24)), List.of());
        final Vec3 palm = bot.palm(striding, sword, Leg.RIGHT);
        final Vec3 free = bot.palm(striding, new Hands(), Leg.RIGHT);
        assertEquals(22, palm.x(), 2.5, "to its right, where it is held against the chest");
        assertEquals(24, palm.z(), 6, "and ahead");
        assertTrue(palm.y() > 95 && palm.y() < 115, "before the hip: " + palm.y());
        assertTrue(palm.minus(free).length() > 15, "elsewhere than a free arm has it");
        assertEquals(bot.palm(striding, new Hands(), Leg.LEFT).z(), bot.palm(striding, sword, Leg.LEFT).z(), 1e-9,
                "its left arm swings as it did");
        final Hands melon = new Hands(new Holding(new Spot(-16, -46, 42)), new Holding(new Spot(16, -46, 42)),
                List.of());
        final Vec3 left = bot.palm(striding, melon, Leg.LEFT);
        final Vec3 right = bot.palm(striding, melon, Leg.RIGHT);
        assertEquals(32, right.x() - left.x(), 3, "a hand each side of what is carried");
        assertEquals(left.y(), right.y(), 1.5);
        assertEquals(left.z(), right.z(), 1.5);
        assertEquals(bot.held(striding, melon).size(), bot.held(striding).size(), "the same parts, held otherwise");
    }

    @Test
    void twoLegsCarryingAGunWalkAsTheBotDoesAndTakeNoNoticeOfHands() {
        final GunBot gun = new GunBot();
        assertEquals(new BodyPlans.LegsOnly(), gun.plan());
        assertEquals(new BodyPlans.Humanoid(), new Bot().plan());
        assertEquals(man.sizes().hips(), gun.sizes().hips(), 0, "the same legs");
        assertTrue(gun.sizes().tall() < man.sizes().tall(), "and less above them");
        final OnFeet striding = new OnFeet(level(30, -9.5), level(-30, 9.5), new Spot(0, 0, 320), 0, 0.42, 0,
                Leg.LEFT);
        final List<Courier.Placed> walked = gun.held(striding);
        final List<Courier.Placed> bot = man.held(striding);
        double lowest = Double.POSITIVE_INFINITY;
        double highest = 0;
        for (final Courier.Placed part : walked) {
            lowest = Math.min(lowest, part.stands().at(1, 3));
            highest = Math.max(highest, part.stands().at(1, 3));
        }
        assertEquals(high(bot, Limb.LEFT_FOOT), lowest, 1e-9, "its feet where the bot's are");
        assertTrue(highest > 135 && highest < 150, "its sight on top, lower than a head: " + highest);
        assertEquals(walked.size(), gun.held(striding, new Hands(new Holding(new Spot(22, -42, 24)),
                new Holding(new Spot(22, -42, 24)), List.of())).size(), "what is offered its arms falls away");
        assertTrue(gun.held(new InTheAir(new Spot(0, 250, 300), nowhere, 0, Leg.LEFT)).size() == walked.size()
                && gun.held(new OnJets(new Spot(0, 100, 0), 0.8, 0, Leg.LEFT)).size() == walked.size(),
                "in the air and on its jets too");
    }
}
