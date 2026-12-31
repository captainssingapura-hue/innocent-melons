package melons.innocent.demos.resort;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.Highlighted;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * The summit platform picked out on the resort's own land: it lies west and a little south of the land's middle, some
 * 160 m across, and the land under its middle is the main peak's, some 1,200 m over the sea. Passed over where the
 * resort's leaves have not been filled.
 */
class ResortHighlightsTest {

    @Test
    void theSummitPlatformLiesOnThePeakOfTheResortsLand() {
        final Highlighted platform = new ResortHighlights().on(new ResortAreas().areas().getFirst());
        assertEquals(-48_000, java.util.Arrays.stream(platform.across()).average().orElse(0), 3_000);
        assertEquals(-16_000, java.util.Arrays.stream(platform.along()).average().orElse(0), 3_000);
        final RealLand land;
        try {
            land = new ResortBase().land();
        } catch (final IllegalStateException uncached) {
            assumeTrue(false, "the resort's leaves have not been filled");
            return;
        }
        final Vec3 middle = platform.middle(land.relief());
        final double overTheSea = middle.y() / 100 + land.heights().base();
        assertTrue(overTheSea > 1_180 && overTheSea < 1_215, "the platform's middle is " + overTheSea + " m up");
    }
}
