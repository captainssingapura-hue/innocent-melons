package melons.innocent.testkit.curved;

import com.example.fxsuite.vulkan.onfoot.OnThings;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.Sight;
import melons.innocent.core.surface.Underfoot;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The core's walker on the spiral ramp, the vault and the dome, each an object with room whose top is a surface.
 * Standing on a surface and landing on one come first: steered up the ramp it climbs both turns on the deck
 * itself, and jumping as it runs up, it comes down on the deck and never under it. What it meets otherwise bars
 * it: from the ground it is stopped by the deck's side where the deck is higher than a step, steps onto it where
 * it is lower, walks under it where there is room and is stopped where the deck comes down to its head. It
 * walks through the vault and over it; and what stands between two spots hides one from the other.
 */
class SpiralRampTest {

    private final Curves curves = new Curves();
    private final Spot middle = curves.placed(Curves.RAMP).at();
    private final Underfoot underfoot = new Underfoot(curves.world(), new Ground(), curves);

    private OnThings stage(final Spot feet, final double yaw) {
        final OnThings stage = new OnThings(curves.world().core(), curves.world().state(), curves);
        stage.set(feet, yaw);
        return stage;
    }

    /** A spot on the ground under the ramp's middle line, so many degrees round it from its foot. */
    private Spot round(final double degrees, final double out) {
        final double way = Math.toRadians(270 + degrees);
        return new Spot(middle.across() + out * Math.sin(way), 0, middle.along() + out * Math.cos(way));
    }

    /** How far round the ramp from its foot a spot is, in degrees, less than a turn. */
    private double turned(final Spot feet) {
        final double way = Math.toDegrees(
                Math.atan2(feet.across() - middle.across(), feet.along() - middle.along()));
        return ((way - 270) % 360 + 360) % 360;
    }

    /**
     * What a walker is asked to follow the ramp's middle line: onward, turning right, where {@code onward} is one;
     * back down it, where it is less than nothing; held back toward the line where it strays.
     */
    private Wish along(final Standing now, final int onward, final boolean jump) {
        final double x = now.feet().across() - middle.across();
        final double z = now.feet().along() - middle.along();
        final double wanted = Math.toDegrees(Math.atan2(x, z)) + 90 * onward
                + onward * Math.max(-30, Math.min(30, 0.2 * (Math.hypot(x, z) - 900)));
        return new Wish(1, 0, ((wanted - now.yaw()) % 360 + 540) % 360 - 180, true, jump);
    }

    /** How high the ramp's deck is under a walker's feet; nothing said, where it is not over the ramp. */
    private Optional<Double> deck(final Standing now) {
        return underfoot.under(now.feet().plus(new Spot(0, 150, 0)), 400)
                .filter(found -> found.patch().provider().equals(Curves.RAMP)).map(found -> found.at().up());
    }

    @Test
    void steeredUpTheRampItClimbsBothTurnsOnTheDeckItself() {
        final OnThings stage = stage(round(0, 900).plus(new Spot(0, 0, -60)), 0);
        Standing now = stage.standing();
        double steepest = 0;
        int ticks = 0;
        while (now.feet().up() < 700 && ticks < 3_000) {
            final double before = now.feet().up();
            now = stage.ticked(along(now, 1, false));
            // once it is on the deck: its foot is a kerb of six centimetres, stepped up onto
            steepest = before > 6 ? Math.max(steepest, Math.abs(now.feet().up() - before)) : steepest;
            ticks++;
        }
        assertTrue(now.feet().up() >= 700, "up both turns, to " + now.feet().up() + " in " + ticks + " ticks");
        assertEquals(Optional.of(Curves.RAMP), now.on());
        assertEquals(deck(now).orElseThrow(), now.feet().up(), 1e-6, "its feet on the deck itself");
        assertTrue(steepest < 1, "and never a step up or down: " + steepest);
    }

    @Test
    void jumpingAsItRunsUpTheRampItComesDownOnTheDeckAndNeverUnderIt() {
        final OnThings stage = stage(round(0, 900).plus(new Spot(0, 0, -60)), 0);
        Standing now = stage.standing();
        int jumps = 0;
        boolean aloft = false;
        for (int tick = 0; tick < 1_200; tick++) {
            // a jump gathered for a third of each second, and let go
            now = stage.ticked(along(now, 1, tick > 240 && tick % 120 < 40));
            final double feet = now.feet().up();
            deck(now).ifPresent(deck -> assertTrue(feet >= deck - 0.5,
                    "never under the deck: " + feet + ", " + deck));
            jumps += aloft && now.afoot() ? 1 : 0;
            aloft = !now.afoot();
        }
        assertTrue(jumps >= 5, "it jumped and came down again and again: " + jumps);
        assertEquals(Optional.of(Curves.RAMP), now.on(), "and is on the ramp still, at " + now.feet());
        assertTrue(now.feet().up() > 100, "having climbed as it went");
    }

    @Test
    void fromTheGroundItIsStoppedByTheDecksSideWhereItIsHighAndStepsOntoItWhereItIsLow() {
        // a quarter turn up the deck is at its chest: it comes at it from outside, square to its edge
        final OnThings high = stage(round(90, 1_400), 180);
        Standing now = high.standing();
        for (int tick = 0; tick < 480; tick++) {
            now = high.ticked(new Wish(1, 0, 0, true, false));
        }
        assertEquals(Optional.of("the ground"), now.on());
        assertEquals(1_100 + 32, now.feet().minus(middle).length(), 3, "stopped with its side at the deck's edge");
        // just beyond its foot the deck is no higher than a step: it steps up onto it
        final OnThings low = stage(round(4, 1_400), 94);
        Standing stepped = low.standing();
        for (int tick = 0; tick < 100 && !stepped.on().equals(Optional.of(Curves.RAMP)); tick++) {
            stepped = low.ticked(new Wish(1, 0, 0, true, false));
        }
        assertEquals(Optional.of(Curves.RAMP), stepped.on(), "onto the deck, at " + stepped.feet());
    }

    @Test
    void underTheRampItWalksWhereThereIsRoomAndIsStoppedWhereTheDeckComesDownToItsHead() {
        // three quarters of a turn round, the deck is well over its head: it walks back down under it
        final OnThings stage = stage(round(270, 900), 180);
        Standing now = stage.standing();
        for (int tick = 0; tick < 1_800; tick++) {
            now = stage.ticked(along(now, -1, false));
            assertEquals(0, now.feet().up(), 1e-9, "on the ground all the way");
        }
        // the deck's underside is as high as it is tall 212 degrees round, and it is 32 cm from middle to side
        // and the deck is banked, so pressed on, it slides a little to where the underside is higher
        assertEquals(210, turned(now.feet()), 6, "stopped where the deck comes down to its head");
        assertTrue(now.going().length() < 1, "and standing there");
    }

    @Test
    void itWalksThroughTheVaultAndOverIt() {
        final Spot vault = curves.placed(Curves.VAULT).at();
        final OnThings through = stage(new Spot(vault.across(), 0, vault.along() - 900), 0);
        Standing now = through.standing();
        for (int tick = 0; tick < 360; tick++) {
            now = through.ticked(new Wish(1, 0, 0, true, false));
            assertEquals(Optional.of("the ground"), now.on(), "under it, on the ground");
        }
        assertTrue(now.feet().along() > vault.along() + 800, "and out of its far end");
        final OnThings over = stage(new Spot(vault.across() - 1_000, 0, vault.along()), 90);
        double highest = 0;
        for (int tick = 0; tick < 480; tick++) {
            highest = Math.max(highest, over.ticked(new Wish(1, 0, 0, true, false)).feet().up());
        }
        assertEquals(300, highest, 1, "over its crown");
        assertTrue(over.standing().feet().across() > vault.across() + 800, "and down its far flank");
        assertEquals(Optional.of("the ground"), over.standing().on());
    }

    @Test
    void whatStandsBetweenTwoSpotsHidesOneFromTheOther() {
        final Sight sight = new Sight(curves.world().state());
        final Spot under = round(180, 900).plus(new Spot(0, 100, 0));
        assertTrue(sight.clear(under, under.plus(new Spot(0, 250, 0))) < 0.5, "the deck is between");
        assertEquals(1, sight.clear(under, under.plus(new Spot(300, 0, 0))), 0, "nothing beside it under the deck");
        final Spot vault = curves.placed(Curves.VAULT).at();
        assertTrue(sight.clear(new Spot(vault.across(), 100, vault.along()),
                new Spot(vault.across(), 600, vault.along())) < 1, "nor is the sky seen from inside the vault");
    }

    @Test
    void standingAcrossTheDomesFlankEachFootIsOnItsOwnGroundAndItsGroundRisesToTheSideTheDomeIs() {
        final Spot dome = curves.placed(Curves.DOME).at();
        // five metres out from its middle, where it rises a little under one in two; facing along its flank
        final Spot over = new Spot(dome.across(), 400, dome.along() + 500);
        final double surface = underfoot.under(over, 400).orElseThrow().at().up();
        final OnThings stage = stage(new Spot(over.across(), surface, over.along()), 90);
        final Standing now = stage.ticked(new Wish());
        assertEquals(Optional.of(Curves.DOME), now.on());
        final OnFeet posture = assertInstanceOf(OnFeet.class, now.posture());
        // its right is toward the dome's middle, which is uphill
        assertTrue(posture.right().rise() > 3 && posture.left().rise() < -3,
                "the uphill foot higher and the other lower: " + posture);
        assertEquals(19 * 500 / Math.sqrt(1_223.6 * 1_223.6 - 500 * 500),
                posture.right().rise() - posture.left().rise(), 0.3, "by the flank's rise across its stance");
        assertTrue(posture.right().faces().across() < -0.3 && Math.abs(posture.right().faces().along()) < 0.05,
                "the ground rising to its right, and level ahead: " + posture.right().faces());
    }
}
