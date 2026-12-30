package melons.innocent.core.air;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What the air does to a rotor. */
class DiscTest {

    private static final Spot UP = new Spot(0, 1, 0);

    /** Leant back in the air that goes by, nothing else turning it. */
    @Test
    void theAirAloneBringsAGyroplanesRotorToASpeedOfItsOwn() {
        final Disc disc = new Disc(new Blades(4.2, 0.44, 0.06), 1.2);
        for (final double begun : new double[] {15, 60}) {
            double turns = begun;
            for (int step = 0; step < 60 * 120; step++) {
                turns += disc.lift(new Spot(0, 0, 25), new Spot(0, Math.cos(0.15), -Math.sin(0.15)), turns).wrung()
                        / 200 / 120;
            }
            assertEquals(37, turns, 7, "about as fast as such rotors turn, begun at " + begun);
        }
    }

    /** As every rotor that hovers does, it takes the power it blows the air down with, and some half as much again. */
    @Test
    void hoveringItTakesThePowerItBlowsTheAirDownWithAndSomeMore() {
        final Disc disc = new Disc(new Blades(1.2, 0.36, 0.23), 1.2);
        final Disc.Lift lift = disc.lift(new Spot(0, 0, 0), UP, 140);
        final double blows = lift.lifts() * Math.sqrt(lift.lifts() / (2 * 1.2 * Math.PI * 1.44));
        final double takes = -lift.wrung() * 140;
        assertTrue(takes > 1.1 * blows && takes < 1.6 * blows, () -> takes + " W, to blow with " + blows);
    }

    @Test
    void itLiftsLessGoingUpAndInThinnerAir() {
        final Blades blades = new Blades(1.2, 0.36, 0.23);
        final double hovering = new Disc(blades, 1.2).lift(new Spot(0, 0, 0), UP, 140).lifts();
        assertTrue(new Disc(blades, 1.2).lift(new Spot(0, 5, 0), UP, 140).lifts() < 0.9 * hovering);
        assertTrue(new Disc(blades, 0.8).lift(new Spot(0, 0, 0), UP, 140).lifts() < 0.75 * hovering);
    }
}
