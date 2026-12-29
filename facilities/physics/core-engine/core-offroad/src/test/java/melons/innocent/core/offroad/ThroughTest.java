package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A vehicle driven by an engine and gears of its own. */
class ThroughTest {

    private static final double PUSHES = 4_000;

    /** One that pushes so hard whatever it turns, and counts the seconds it has. */
    private record Steadily(double pushes, double seconds, Rims felt) implements Drivetrain {

        @Override
        public Given turned(final Rims rims, final double drive, final double step) {
            return new Given(new Steadily(pushes, seconds + step, rims), drive * pushes);
        }

        @Override
        public double rpm() {
            return 0;
        }

        @Override
        public String gear() {
            return "";
        }
    }

    private Rough driven(final double drive, final double steep, final double seconds) {
        final Driven driven = new Driven(Driven.slope(steep), 1, new Spot(0, 0.02, 0), Driven.climbing(steep));
        return driven.through(new Steadily(PUSHES, 0, null)).told(new Asked(drive, 0, 0, 0), seconds).now();
    }

    private Steadily after(final Rough now) {
        return (Steadily) now.through().orElseThrow();
    }

    @Test
    void itGoesAsHardAsItsOwnEnginePushes() {
        final Rough now = driven(1, 0, 4);
        final double most = PUSHES / now.build().mass() * 4;
        assertTrue(now.speed() < most && now.speed() > 0.75 * most, now.speed() + " of " + most);
        assertTrue(driven(-1, 0, 2).speed() < -1, "and back");
    }

    @Test
    void itsEngineIsSteppedWithItAndNoFaster() {
        assertEquals(1.5, after(driven(0.3, 0, 1.5)).seconds(), 1e-9);
    }

    /** Which its gears are chosen by. */
    @Test
    void itsEngineFeelsTheHill() {
        final double level = after(driven(1, 0, 1)).felt().against();
        final Rough up = driven(1, 0.1, 1);
        assertEquals(up.build().mass() * Driven.G * Math.sin(Math.atan(0.1)), after(up).felt().against() - level, 100);
    }

    @Test
    void itStandsWhereNothingIsAskedOfIt() {
        final Rough now = driven(0, 0, 2);
        assertEquals(0, now.speed(), 0.01);
    }
}
