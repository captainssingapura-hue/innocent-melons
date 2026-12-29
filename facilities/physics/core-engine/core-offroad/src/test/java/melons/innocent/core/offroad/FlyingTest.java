package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Dampers;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Rotary;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Weight;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A gyroplane: a body on three wheels like any other, till the air going up through its rotor lifts it. */
class FlyingTest {

    private static final Asked FULL = new Asked(1, 0, 0, 0);
    private static final Asked NOTHING = new Asked();
    private static final Asked DOWN = new Asked(0, 1, 0, 0);

    private final Rotary rotary = new Rotary(4.2, 0.44, 0.06, 200, new Spot(0, 2.62, -1.6), Math.toRadians(9), 23,
            new Spot(0, 1.25, -2.56), new Spot(0, 0.95, -3.6), 0.75, 0.6, 26);

    private Sheet sheet() {
        final Tyre tyre = new Tyre(0.2, 0.12);
        final Dampers dampers = new Dampers(0.5, 0.8);
        return new Sheet(new Weight(480, 1.05, 580, 1.05), new Carried.OnWheels(List.of(
                new Axle(0, List.of(0.0), tyre, false, false, Math.toRadians(30), new Springs(Springs.Hung.APART,
                        14_000, 0, 0.1, 0.06).on(dampers)),
                new Axle(1.6, 1.9, tyre, new Springs(Springs.Hung.APART, 26_000, 0, 0.16, 0.08).on(dampers))), 0.14,
                new Handling(0.8, 0.1, 0, 4, 0.5, 2, 5, 0.15), false).flying(rotary), Optional.of(new Power(84_000, 5.8,
                        0.75, 0.015)), List.of(new Block(Block.Sort.BODY, "pod", 0.72, 0.24, 1.6, -2.5, 0.62)));
    }

    /** On ground that goes on far enough to come down on again. */
    private Driven flown(final double seconds) {
        return new Driven(Driven.box(new Scene(), "ground", new Spot(3_000, 10, 6_000), new
                Spot(0, 0, 0), new Turn(), true), sheet(), new Spot(0, 0.02, 0)).told(FULL,
                        seconds);
    }

    private double turns(final Driven one) {
        return one.now().rotor().orElseThrow().turns();
    }

    private double banked(final Rough now) {
        return Math.toDegrees(Math.asin(now.ahead().cross(now.over()).up()));
    }

    /** Leant back in the air that goes by, nothing else turning it. */
    @Test
    void theAirAloneBringsARotorToASpeedOfItsOwn() {
        final Disc disc = new Disc(rotary);
        for (final double begun : new double[] {15, 60}) {
            double turns = begun;
            for (int step = 0; step < 60 * 120; step++) {
                turns += disc.lift(new Spot(0, 0, 25), new Spot(0, Math.cos(0.15), -Math.sin(0.15)), turns).wrung()
                        / rotary.heavy() / 120;
            }
            assertEquals(37, turns, 7, "about as fast as such rotors turn, begun at " + begun);
        }
    }

    @Test
    void itsRotorIsTurnedBeforeItRolls() {
        final Driven one = flown(2);
        assertTrue(turns(one) > 5 && one.now().speed() < 0.1, () -> turns(one) + " at " + one.now().speed());
        one.told(FULL, 6);
        assertTrue(one.now().speed() > 10 && one.now().standing() > 0, () -> "it rolls first: " + one.now().speed());
    }

    @Test
    void itTakesOffInAShortRunAndClimbs() {
        final Driven one = flown(5);
        while (one.now().standing() > 0 && one.now().nought().along() < 400) {
            one.told(FULL, 0.1);
        }
        assertTrue(one.now().nought().along() < 260, () -> "off the ground after " + one.now().nought());
        final double before = one.now().nought().up();
        one.told(FULL, 20);
        final double climbs = (one.now().nought().up() - before) / 20;
        assertTrue(climbs > 1.5 && climbs < 8, () -> "it climbs " + climbs + " m/s");
        assertTrue(one.now().over().up() > 0.95);
    }

    @Test
    void steeredHardAsItRollsItStaysOnItsWheels() {
        final Driven one = flown(4).told(new Asked(1, 0, -1, 0), 9);
        assertTrue(one.now().over().up() > 0.85, () -> "it leans " + one.now().over());
        assertTrue(one.now().ahead().across() < -0.2 || one.now().ahead().along() < 0, () -> "and goes to its left: "
                + one.now().ahead());
    }

    @Test
    void letGoItFliesLevelAndSteeredItBanksRound() {
        final Driven one = flown(30).told(NOTHING, 12);
        final double high = one.now().nought().up();
        one.told(NOTHING, 15);
        assertEquals(high, one.now().nought().up(), 5);
        assertTrue(one.now().speed() > 18 && one.now().speed() < 35);
        assertEquals(0, one.now().ahead().across(), 0.02, "and straight on");
        one.told(new Asked(0, 0, 1, 0), 5);
        assertTrue(banked(one.now()) > 20 && banked(one.now()) < 45, () -> "banked " + banked(one.now()));
        assertTrue(one.now().ahead().across() > 0.5, () -> "round to its right: " + one.now().ahead());
        assertEquals(high, one.now().nought().up(), 12, "without falling out of it");
    }

    @Test
    void itComesDownGentlyLandsAndStandsStill() {
        final Driven one = flown(24);
        double fell = 0;
        while (one.now().standing() == 0 && one.now().nought().up() > -1) {
            fell = one.now().moves().goes().up();
            one.told(DOWN, 0.05);
        }
        final double sank = fell;
        assertTrue(sank > -4 && sank < 0, () -> "it comes down at " + sank);
        one.told(DOWN, 25);
        assertEquals(1, one.now().over().up(), 0.01);
        assertEquals(0, one.now().moves().goes().length(), 0.02);
        assertEquals(3, one.now().standing());
        assertEquals(0, turns(one), "its rotor stopped too");
    }
}
