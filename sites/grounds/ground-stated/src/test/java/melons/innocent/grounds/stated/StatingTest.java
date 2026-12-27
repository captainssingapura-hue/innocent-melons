package melons.innocent.grounds.stated;

import melons.innocent.grounds.real.Covering;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is stated outlives a walk, and is of one land. */
class StatingTest {

    private final Stating stating = new Stating();

    private Natural land(final String name) {
        return new Natural(name, 500, 3_700, new Covering(9_999, 3_500, 3_300), Set.of());
    }

    @Test
    void aLandOpenedAgainIsAsItWasLastStated() {
        stating.began(land("a ridge"));
        stating.state(now -> now.warmer(3));
        stating.ended();
        assertTrue(stating.natural().isEmpty());

        stating.began(land("a ridge"));

        assertEquals(3, stating.stated().warmer());
    }

    @Test
    void anotherLandBeginsWithNothingStated() {
        stating.began(land("a ridge"));
        stating.state(now -> now.warmer(3));

        stating.began(land("a peak"));

        assertEquals(new Stated(), stating.stated());
    }
}
