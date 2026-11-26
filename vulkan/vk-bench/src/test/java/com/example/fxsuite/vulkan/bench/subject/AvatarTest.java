package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Upright;
import melons.innocent.physics.existences.BodyPlans;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The bot as an avatar of the humanoid plan: a figure the core's walking engine can walk. It says its sizes, the
 * man's and the woman's each their own; and it holds every posture of the plan. On its feet, each foot is on its
 * own ground and each sole lies as its ground faces, its toe up where the ground rises ahead and its right edge up
 * where it rises to the right; crouched, the whole of it is lower; in the air the leg the posture says leads is
 * the one raised; and on its jets their flames are lit. The same posture gives the same parts.
 */
class AvatarTest {

    private final Avatar<BodyPlans.Humanoid, Biped, Upright> man = new Bot();
    private final Spot nowhere = new Spot(0, 0, 0);
    private final Spot up = new Spot(0, 1, 0);

    private OnFeet standing(final Foot left, final Foot right, final double crouch) {
        return new OnFeet(left, right, nowhere, 0, crouch, Leg.LEFT);
    }

    private Foot level(final double aside) {
        return new Foot(1, 0, aside, 0, up);
    }

    /** How high a spot of the first part of {@code limb} is, the spot said in the part's own unit box. */
    private double high(final List<Courier.Placed> held, final Limb limb, final Vec3 spot) {
        final List<Courier.Piece> pieces = new Bot().pieces();
        for (int part = pieces.size() - 1; part >= 0; part--) {
            if (pieces.get(part).limb() == limb) {
                return held.get(part).stands().times(new Mat4(spot)).at(1, 3);
            }
        }
        throw new IllegalArgumentException("no part of " + limb);
    }

    private double high(final List<Courier.Placed> held, final Limb limb) {
        return high(held, limb, new Vec3(0, 0, 0));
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
        final List<Courier.Placed> held = man.held(standing(level(-9.5), level(9.5), 0));
        assertEquals(high(held, Limb.LEFT_FOOT), high(held, Limb.RIGHT_FOOT), 1e-9);
        assertEquals(3.5, high(held, Limb.LEFT_FOOT), 0.2, "its feet's middles a little over the ground");
        assertTrue(high(held, Limb.HEAD) > 150, "and its head up");
        final List<Courier.Placed> again = man.held(standing(level(-9.5), level(9.5), 0));
        for (final Limb limb : Limb.values()) {
            assertEquals(high(held, limb), high(again, limb), 0, "the same again: " + limb);
        }
    }

    @Test
    void acrossASlopeEachFootIsOnItsOwnGroundAndItsRightEdgeIsUpWhereTheGroundRisesToTheRight() {
        final Spot faces = new Spot(-0.4, 1, 0).unit();
        final List<Courier.Placed> held = man.held(standing(new Foot(1, 0, -9.5, -3.8, faces),
                new Foot(1, 0, 9.5, 3.8, faces), 0));
        assertEquals(7.6, high(held, Limb.RIGHT_FOOT) - high(held, Limb.LEFT_FOOT), 0.3,
                "the right foot as much higher as its ground is");
        assertEquals(-3.8 + 3.5, high(held, Limb.LEFT_FOOT), 0.6, "and the left on the lower ground");
        assertTrue(high(held, Limb.RIGHT_FOOT, new Vec3(0.5, 0, 0)) - high(held, Limb.RIGHT_FOOT,
                new Vec3(-0.5, 0, 0)) > 2, "its sole lying as the ground does, its right edge up");
    }

    @Test
    void facingUpASlopeItsToesAreUp() {
        final Spot faces = new Spot(0, 1, -0.3).unit();
        final List<Courier.Placed> held = man.held(standing(new Foot(1, 0, -9.5, 0, faces),
                new Foot(1, 0, 9.5, 0, faces), 0));
        final double toe = high(held, Limb.LEFT_FOOT, new Vec3(0, 0, 0.5));
        final double heel = high(held, Limb.LEFT_FOOT, new Vec3(0, 0, -0.5));
        assertEquals(26 * 0.3 / Math.hypot(1, 0.3), toe - heel, 0.5, "its sole as steep as the ground");
    }

    @Test
    void crouchedTheWholeOfItIsLowerAndItsFeetStayOnTheGround() {
        final List<Courier.Placed> upright = man.held(standing(level(-9.5), level(9.5), 0));
        final List<Courier.Placed> crouched = man.held(standing(level(-9.5), level(9.5), 1));
        assertEquals(22, high(upright, Limb.HEAD) - high(crouched, Limb.HEAD), 1.5);
        assertEquals(high(upright, Limb.LEFT_FOOT), high(crouched, Limb.LEFT_FOOT), 0.6);
    }

    @Test
    void inTheAirTheLegThePostureSaysLeadsIsTheOneRaisedAndOnItsJetsTheirFlamesAreLit() {
        final Spot rising = new Spot(0, 250, 300);
        final List<Courier.Placed> one = man.held(new InTheAir(rising, nowhere, 0, Leg.RIGHT));
        final List<Courier.Placed> other = man.held(new InTheAir(rising, nowhere, 0, Leg.LEFT));
        assertNotEquals(high(one, Limb.LEFT_FOOT), high(one, Limb.RIGHT_FOOT), "one knee raised, one leg trailing");
        assertEquals(high(one, Limb.LEFT_FOOT), high(other, Limb.RIGHT_FOOT), 1e-9, "and changed about");
        final List<Courier.Placed> jetted = man.held(new OnJets(new Spot(0, 100, 0), 0.8, 0, Leg.LEFT));
        assertTrue(jetted.size() > one.size(), "two flames more than with its jets off");
    }
}
