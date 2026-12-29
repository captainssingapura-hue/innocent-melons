package melons.innocent.vehicles.driven;

import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.powertrain.mocks.UsualUnit;
import melons.innocent.powertrain.running.Motor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An engine turning a propeller, which holds it back the harder the faster it turns. */
class PushingTest {

    private static final double STEP = 1.0 / 480;
    private static final double MOST = 2_800;

    private final Motor motor = UsualUnit.GYROPLANE.unit().engine().motor();

    private Drivetrain.Given after(final double drive, final double speed, final double seconds) {
        Drivetrain.Given now = new Drivetrain.Given(new Pushing(motor, MOST), 0);
        for (double at = 0; at < seconds; at += STEP) {
            now = now.next().turned(new Drivetrain.Rims(speed, 0, 0, 0, 480, 0), drive, STEP);
        }
        return now;
    }

    @Test
    void flatOutItComesToItsMostAndPushesSo() {
        final Drivetrain.Given flat = after(1, 0, 5);
        assertEquals(motor.limit(), flat.next().rpm(), 0.05 * motor.limit());
        assertEquals(MOST, flat.pushes(), 0.1 * MOST);
    }

    @Test
    void idlingItHardlyPushesAndTheFasterItGoesTheLess() {
        assertTrue(after(0, 0, 5).pushes() < 0.1 * MOST);
        assertTrue(after(1, 30, 5).pushes() < 0.75 * after(1, 0, 5).pushes());
        assertTrue(after(0, 30, 5).pushes() <= 0, "it holds back a little");
    }
}
