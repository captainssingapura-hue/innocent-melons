package melons.innocent.math.fingerprint;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** The same for the same numbers; another for one digit other, another order, or one more. */
class FingerprintTest {

    private final Fingerprint nothing = new Fingerprint();

    @Test
    void theSameForTheSameNumbers() {
        assertEquals(nothing.with(1.5).with(2.5), nothing.with(1.5).with(2.5));
        assertEquals(nothing.with(0.0), nothing.with(-0.0));
        assertEquals(16, nothing.with(1.5).toString().length());
    }

    @Test
    void anotherForOneDigitOtherAnotherOrderOrOneMore() {
        assertNotEquals(nothing.with(1.5), nothing.with(Math.nextUp(1.5)));
        assertNotEquals(nothing.with(1.5).with(2.5), nothing.with(2.5).with(1.5));
        assertNotEquals(nothing, nothing.with(0.0));
        assertNotEquals(nothing.with(0.0), nothing.with(0.0).with(0.0));
    }
}
