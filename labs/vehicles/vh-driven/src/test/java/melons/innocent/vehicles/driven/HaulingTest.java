package melons.innocent.vehicles.driven;

import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.powertrain.mocks.UsualUnit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An engine and its gears turning a vehicle's wheels, on a road that is level and as long as it need be. */
class HaulingTest {

    private static final double STEP = 1.0 / 480;
    private static final double SLIPS = 40_000;
    private static final double RIMS = 90;

    /** A vehicle of so many kilograms on its driven wheels, which hold so many newtons; how it is after a while. */
    private record On(Hauling by, double mass, double holds, double speed, double rims, double gone) {

        On(final UsualUnit unit, final double wheel, final double mass, final double fastest, final double hardest) {
            this(new Hauling(new Behind(unit.unit(), wheel, fastest, hardest)), mass, 0.9 * mass * 9.81, 0, 0, 0);
        }

        On driven(final double drive, final double seconds) {
            On now = this;
            for (double at = 0; at < seconds; at += STEP) {
                now = now.step(drive);
            }
            return now;
        }

        private On step(final double drive) {
            final double held = Math.clamp(SLIPS * (rims - speed), -holds, holds);
            final double against = 0.5 * 1.2 * 0.8 * speed * Math.abs(speed) + 0.012 * mass * 9.81 * Math.signum(speed);
            final Drivetrain.Given given = by.turned(new Drivetrain.Rims(rims, RIMS, held, 0, mass, against), drive,
                    STEP);
            return new On((Hauling) given.next(), mass, holds, speed + (held - against) / mass * STEP, rims + (given
                    .pushes() - held) / RIMS * STEP, gone + speed * STEP);
        }
    }

    private On car() {
        return new On(UsualUnit.CAR, 0.316, 1_525, 1_000, 1e9);
    }

    @Test
    void aFamilysCarGoesUpThroughItsGearsToAsFastAsOneDoes() {
        final On soon = car().driven(1, 9);
        assertTrue(soon.speed() > 70 / 3.6 && soon.speed() < 120 / 3.6, soon.speed() * 3.6 + " km/h");
        assertTrue(Integer.parseInt(soon.by().gear()) > 1);
        final On last = soon.driven(1, 60);
        assertTrue(last.speed() > 160 / 3.6 && last.speed() < 230 / 3.6, last.speed() * 3.6 + " km/h");
    }

    @Test
    void itStandsIdlingTillItsPedalIsDown() {
        final On now = car().driven(0, 3);
        assertEquals(0, now.speed(), 0.01);
        assertEquals(750, now.by().rpm(), 60);
    }

    @Test
    void itGoesBackAndThenAheadAgain() {
        final On back = car().driven(-0.4, 2);
        assertTrue(back.speed() < -1 && "R".equals(back.by().gear()), back.speed() + " in " + back.by().gear());
        assertTrue(back.driven(0, 8).driven(0.5, 3).speed() > 1);
    }

    /** Its throttle shut, its engine holds it back. */
    @Test
    void itSlowsInGearMoreThanTheAirAndItsTyresSlowIt() {
        final On fast = car().driven(1, 9);
        final double slowed = fast.speed() - fast.driven(0, 2).speed();
        final double freely = 2 * (0.5 * 1.2 * 0.8 * fast.speed() * fast.speed() / 1_525 + 0.012 * 9.81);
        assertTrue(slowed > 1.2 * freely, slowed + " beside " + freely);
    }

    @Test
    void itGoesNoFasterThanItIsLet() {
        assertEquals(12, new On(UsualUnit.TRACTOR, 0.9, 5_500, 12, 1e9).driven(1, 40).speed(), 1);
    }

    @Test
    void whatIsRiddenIsPushedNoHarderThanItsRiderDares() {
        final On bold = new On(UsualUnit.MOTORCYCLE, 0.32, 300, 100, 1e9).driven(1, 1.5);
        final On careful = new On(UsualUnit.MOTORCYCLE, 0.32, 300, 100, 1_200).driven(1, 1.5);
        assertTrue(careful.speed() <= 1_200.0 / 300 * 1.5 + 0.2 && careful.speed() < bold.speed(), careful.speed()
                + " and " + bold.speed());
    }
}
