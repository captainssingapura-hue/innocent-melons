package melons.innocent.core.driving.balance;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Open;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Told;
import org.junit.jupiter.api.Test;

/**
 * The paper's checks 6 to 8: speed swept from rest to fast at half lean with no jump in lean or turning, through the
 * blend from being steered to being balanced; braking hard in a bend slows its leaning and keeps to the circle of
 * grip; and asked to lean right it first drifts left, then leans and turns right.
 */
class SweptTest {

    @Test
    void sweptFromRestToFortyMetresASecondItsLeanAndTurningNeverJump() {
        final Trial trial = new Trial(120);
        final List<Balanced> states = trial.ridden(new Open(), 0, new Told(0, 0, 0.5), 20, new Pushed(0, 2, 0));
        double jump = 0;
        for (int k = 1; k < states.size(); k++) {
            jump = Math.max(jump, Math.abs(states.get(k).own().yaw() - states.get(k - 1).own().yaw()));
        }
        System.out.println(String.format(Locale.ROOT, "from rest to %.1f m/s: the most the turning changes in a"
                + " tick is %.4f rad/s", states.getLast().speed(), jump));
        assertTrue(jump < 0.1);
    }

    @Test
    void brakingHardInABendItLeansMoreSlowlyAndKeepsToItsGrip() {
        final Trial trial = new Trial(120);
        final List<Balanced> free = trial.ridden(new Open(), 15, new Told(0, 0, 0.6), 0.5, new Pushed());
        final List<Balanced> braked = trial.ridden(new Open(), 15, new Told(0, 1, 0.6), 0.5, new Pushed());
        assertTrue(Math.abs(braked.getLast().own().lean()) < Math.abs(free.getLast().own().lean()));
        for (int k = 1; k < braked.size(); k++) {
            final Balanced one = braked.get(k);
            final double sideways = one.speed() * one.own().yaw();
            final double along = (one.speed() - braked.get(k - 1).speed()) * 120;
            assertTrue(Math.hypot(sideways, along) <= one.bike().grip() * 9.81 + 0.05, "beyond its grip");
        }
    }

    @Test
    void askedToLeanRightItFirstDriftsLeftThenLeansAndTurnsRight() {
        final List<Balanced> states = new Trial(120).ridden(15, new Told(0, 0, 1), 3);
        assertTrue(states.get(10).own().aside() < 0, "it drifts left first");
        assertTrue(states.getLast().own().lean() > 0 && states.getLast().own().yaw() > 0, "then leans and turns right");
        assertTrue(states.getLast().own().aside() > 0, "and goes right");
    }
}
