package melons.innocent.extended.travel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A wheel on its spring: half as much of the wheel's way at the spring is a quarter as stiff at the wheel. */
class SprungWheelTest {

    private static final double NEAR = 1e-9;
    private final Tabled half = new Tabled(up -> 40 - up / 2, 12);

    @Test
    void lookedUpAsItIs() {
        final Tabled curved = new Tabled(up -> 40 - up / 2 + up * up / 100, 12);
        assertEquals(40 - 1.75 + 0.1225, curved.of(3.5), 0.003);
        assertEquals(-0.5 + 0.06, curved.grows(3), NEAR);
        assertEquals(32.5, half.of(15), NEAR, "straight on past its end");
    }

    @Test
    void aQuarterAsStiffAtTheWheel() {
        final SprungWheel wheel = new SprungWheel(half, (own, shorter) -> own + 400 * shorter, 3_000, new Stops(8, 11));
        assertEquals(3_000, wheel.push(0), NEAR);
        assertEquals(3_000 + 5 * 100, wheel.push(5), NEAR);
        assertEquals(3_000 - 5 * 100, wheel.push(-5), NEAR);
    }

    @Test
    void stoppedAtEitherEnd() {
        final Stops stops = new Stops(8, 11);
        assertEquals(0, stops.push(8), NEAR);
        assertEquals(0, stops.push(-11), NEAR);
        assertEquals(2 * (2_500 + 1_600), stops.push(10), NEAR);
        assertTrue(stops.push(-12) < -10_000);
    }
}
