package melons.innocent.grounds.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A peak in sight of the eye is analysed and then known by what it is named; one hidden behind a higher is not
 * looked at until the eye has it in sight; and one under the height asked is left alone.
 */
class PeaksTest {

    /** A high cone in the middle, a lower one behind it to the east, and a low one off to the north-west. */
    private record Cones() implements Heights {
        @Override
        public double high(final double across, final double along) {
            final double middle = 120_000 - 0.8 * Math.hypot(across, along);
            final double behind = 50_000 - 0.8 * Math.hypot(across - 200_000, along);
            final double low = 20_000 - 0.8 * Math.hypot(across + 300_000, along - 150_000);
            return Math.max(0, Math.max(middle, Math.max(behind, low)));
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.ROCK;
        }
    }

    private final Relief relief = new Relief(new Cones(), 800_000, 400_000, 100_000, 3_125);

    @Test
    void aRayBetweenTwoSpotsIsClearOverOpenLandAndNotThroughAHill() {
        final Sighting sighting = new Sighting(relief);
        assertTrue(sighting.clear(new Spot(-300_000, 10_000, 0), new Spot(0, 123_000, 0)));
        assertFalse(sighting.clear(new Spot(-300_000, 10_000, 0), new Spot(200_000, 53_000, 0)),
                "the middle cone stands between");
        assertTrue(sighting.clear(new Spot(300_000, 10_000, 0), new Spot(200_000, 53_000, 0)));
    }

    @Test
    void aPeakInSightIsAnalysedAndThenKnownAndOneBehindAHigherOnlyOnceItIsInSight() throws InterruptedException {
        final Naming naming = summit -> summit.high() > 100_000 ? Optional.of(new Naming.Name("THE MIDDLE",
                OptionalDouble.of(1_234))) : Optional.empty();
        try (Peaks peaks = new Peaks(relief, naming)) {
            peaks.from(new Spot(-300_000, 10_000, 0), 30_000);
            final List<Peaks.Sign> first = waited(peaks, 1);
            assertEquals(1, first.size(), "the middle cone alone: the one behind is hidden, the low one too low");
            assertTrue(first.getFirst().analysing() && first.getFirst().named().isEmpty());
            Thread.sleep(2_200);
            final Peaks.Sign known = peaks.signs().getFirst();
            assertFalse(known.analysing());
            assertEquals("THE MIDDLE", known.named().orElseThrow().name());
            // round to the east, the one behind comes into sight; nothing is kept of its name, so its height alone
            peaks.from(new Spot(300_000, 10_000, 0), 30_000);
            assertEquals(2, waited(peaks, 2).size());
            Thread.sleep(2_200);
            assertTrue(peaks.signs().get(1).named().isEmpty() && !peaks.signs().get(1).analysing());
            assertEquals(3, peaks.summits().size());
        }
    }

    private List<Peaks.Sign> waited(final Peaks peaks, final int many) throws InterruptedException {
        for (int tried = 0; tried < 100 && peaks.signs().size() < many; tried++) {
            Thread.sleep(50);
        }
        return peaks.signs();
    }
}
