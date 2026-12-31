package melons.innocent.road.tracing;

import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How a road round rises on a land: near it, by few slopes, past what only stands on it, and round to as high. */
class LoopRiseTest {

    private static final double LENGTH = 500_000;
    private static final int MANY = 1_000;
    private final LoopRise rise = new LoopRise(50, 10_000);

    /** A land that rises and falls 5 m to either side once round. */
    private double land(final int k) {
        return 10_000 + 500 * Math.sin(2 * Math.PI * k / MANY);
    }

    @Test
    void itLiesOnTheLandByFewSlopes() {
        final LoopRise.Rising rising = rise.over(IntStream.range(0, MANY).mapToDouble(this::land).toArray(), LENGTH);
        for (int k = 0; k < MANY; k++) {
            assertEquals(land(k), rising.high(k * LENGTH / MANY), 60);
        }
        assertTrue(rising.told().size() <= 8, rising.told().size() + " slopes");
        assertEquals(500 * 2 * Math.PI / LENGTH, rising.steepest(), 0.002);
    }

    @Test
    void itComesRoundAsHighAsItBegan() {
        final LoopRise.Rising rising = rise.over(IntStream.range(0, MANY).mapToDouble(this::land).toArray(), LENGTH);
        assertEquals(rising.high(), rising.high(LENGTH), 0.01);
    }

    @Test
    void aWoodBesideItIsNoHill() {
        final double[] heights = IntStream.range(0, MANY).mapToDouble(k -> land(k) + (k > 300 && k < 310 ? 1_200 : 0))
                .toArray();
        final LoopRise.Rising rising = rise.over(heights, LENGTH);
        assertEquals(land(305), rising.high(305 * LENGTH / MANY), 100);
    }
}
