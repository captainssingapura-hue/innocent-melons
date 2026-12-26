package melons.innocent.core.driving.four;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Told;
import org.junit.jupiter.api.Test;

/** The same run of the car twice comes out the same, tick for tick. */
class CarRunTest {

    private Told told(final Gripped now) {
        final double t = now.going().rolled() / 100;
        return new Told(0.6, t % 300 > 250 ? 0.5 : 0, Math.sin(t / 40));
    }

    @Test
    void theSameRunTwiceGivesTheSameStates() {
        final Drove drove = new Drove(new Car());
        final Gripped set = drove.set(new Hill(0.05, 0.03), 100, 10, new Pushed(0, 2, 0));
        final List<Drove.Ticked> one = drove.driven(set, this::told, 30);
        final List<Drove.Ticked> other = drove.driven(set, this::told, 30);
        assertEquals(one.size(), other.size());
        for (int k = 0; k < one.size(); k++) {
            assertEquals(one.get(k).car(), other.get(k).car(), "tick " + k);
        }
    }
}
