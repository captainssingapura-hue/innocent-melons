package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.wear.Boots;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A rider sat for a ride: the model in riding boots, sat at every five degrees of the bars from lock to lock, each sat
 * from how it sat at the turn before, so it keeps to one way of holding the bars throughout; and between, held as far
 * between the two nearest as the bars are. Its hands within a centimetre and a half of the grips and its feet of the
 * pegs at every quarter of a degree; and straight ahead, as it sat afresh.
 */
class TurningsTest {

    private static final double WITHIN = 1.5;

    private final BikeRidden bike = new BikeRidden();
    private final Turnings turnings = new Turnings(bike, new Seated(), 188, Boots.INSTANCE.under(), 5);

    @Test
    void betweenTheTurnsItWasSatAtItsHandsAndFeetStillReachTheGripsAndPegs() {
        double hands = 0;
        double feet = 0;
        for (double bars = -bike.lock(); bars <= bike.lock() + 1e-9; bars += 0.25) {
            final List<Double> m = turnings.missed(bars);
            hands = Math.max(hands, m.subList(0, 4).stream().mapToDouble(Double::doubleValue).max().orElseThrow());
            feet = Math.max(feet, Math.max(m.get(4), m.get(5)));
        }
        System.out.printf(Locale.ROOT, "%d turns sat; between them, hands off the grips %.2f cm and feet off the pegs"
                + " %.2f cm at worst%n", turnings.sat().size(), hands, feet);
        assertEquals(15, turnings.sat().size(), "every five degrees from lock to lock");
        assertTrue(hands < WITHIN, "the hands on the grips: " + hands);
        assertTrue(feet < WITHIN, "the feet on the pegs: " + feet);
    }

    @Test
    void straightAheadItSitsAsItDoesSatAfresh() {
        final Places straight = bike.places(0);
        final Sitting afresh = new Seated().sat(new Seating(straight.seat(), 188), straight, Boots.INSTANCE.under());
        assertEquals(afresh.pose(), turnings.posed(0), "the same pose");
    }
}
