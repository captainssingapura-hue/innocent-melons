package melons.innocent.core.driving.four;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Open;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Told;
import org.junit.jupiter.api.Test;

/**
 * A car braked first and then steered still turns: braking hard on a straight and then putting its steering all the
 * way over, its tyres give a share to each, so it turns, less tightly, and stops later. It once did not turn at all,
 * the share its tyres gave being taken again each tick of a turn that was itself still coming.
 */
class BrakedAndSteeredTest {

    @Test
    void brakedHardAndThenSteeredItStillTurnsAndStopsLater() {
        final Car car = new Car();
        final Drove drove = new Drove(car);
        final double[] across = new double[3];
        final double[] braking = new double[3];
        final double[] brakes = {0, 0.5, 1};
        for (int k = 0; k < brakes.length; k++) {
            final Gripped straight = drove.driven(drove.set(new Open(), 500, 25, new Pushed()), new Told(0, brakes[k],
                    0), 0.5).getLast().car();
            final List<Drove.Ticked> ticks = drove.driven(straight, new Told(0, brakes[k], 1), 0.8);
            across[k] = ticks.getLast().why().across() / Drove.G;
            braking[k] = -ticks.getLast().why().ahead() / Drove.G;
            System.out.println(String.format(Locale.ROOT, "braked %.1f and then steered all the way: %.2f g across,"
                    + " %.2f g braking, at %.0f km/h", brakes[k], across[k], braking[k], ticks.getLast().car().speed()
                    * 3.6));
        }
        assertTrue(across[2] > 0.25, "braking as hard as it can it still turns: " + across[2]);
        assertTrue(across[2] < across[1] && across[1] < across[0], "less tightly the harder it brakes");
        assertTrue(braking[2] < 0.95 * car.stops() / Drove.G, "and stops later than on a straight");
    }
}
