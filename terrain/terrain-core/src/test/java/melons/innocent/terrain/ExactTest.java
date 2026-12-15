package melons.innocent.terrain;

import melons.innocent.math.curves.Line;
import melons.innocent.math.exactness.Inexact;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** The land worked out by nothing that need not come out the same everywhere; and a ground told from one a hair off. */
class ExactTest {

    /** Ground that slopes up to the right, {@code up} high at the middle. */
    private record Slope(double up) implements Ground {

        @Override
        public Extent extent() {
            return new Extent(-5_000, -5_000, 5_000, 5_000);
        }

        @Override
        public double height(final double x, final double z) {
            return up + x / 10;
        }
    }

    @Test
    void nothingCalledThatNeedNotBeTheSame() {
        assertEquals(List.of(), Stream.of(Ground.class, Line.class).flatMap(one -> new Inexact().in(one).stream())
                .toList());
    }

    @Test
    void aGroundToldFromOneAHairOff() {
        assertEquals(new GroundPrint(new Slope(100), 1_000).fingerprint(),
                new GroundPrint(new Slope(100), 1_000).fingerprint());
        assertNotEquals(new GroundPrint(new Slope(100), 1_000).fingerprint(),
                new GroundPrint(new Slope(Math.nextUp(100)), 1_000).fingerprint());
    }
}
