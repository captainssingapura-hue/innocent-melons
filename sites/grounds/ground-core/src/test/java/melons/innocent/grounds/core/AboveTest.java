package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What of a leaning piece is over a land that is drawn finer than its own points, and what is under it. */
class AboveTest {

    /** Waves a few metres long, which the land's own points, ten metres apart, pass over; it is drawn at every metre. */
    private record Waves() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 100 * Math.sin(across / 150) * Math.cos(along / 200);
        }

        @Override
        public double apart(final double own) {
            return own / 8;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Relief land = new Relief(new Waves(), 100_000, 100_000, 25_000, 800);
    private final Flat piece = new Flat(List.of(new Spot(-1_900, -40, -1_300), new Spot(2_100, 40, -1_300), new Spot(
            2_100, 40, 1_500), new Spot(-1_900, -40, 1_500)));

    private boolean any(final List<Flat> flats, final double across, final double along) {
        return flats.stream().anyMatch(flat -> flat.holds(across, along));
    }

    @Test
    void everySpotOfItIsInWhatIsAboveOrInWhatIsUnderByTheLandAsItIsDrawn() {
        final List<Flat> above = new Above(land).of(List.of(piece));
        final List<Flat> under = new Above(land).under(List.of(piece));
        final Plane plane = piece.plane();
        final Random chance = new Random(4);
        int over = 0;
        for (int k = 0; k < 1_000; k++) {
            final double x = -1_890 + 3_980 * chance.nextDouble();
            final double z = -1_290 + 2_780 * chance.nextDouble();
            final double by = plane.high(x, z) - land.made(x, z);
            if (Math.abs(by) > 0.01) {
                assertEquals(by > 0, any(above, x, z), "above, at " + x + ", " + z);
                assertEquals(by < 0, any(under, x, z), "under, at " + x + ", " + z);
                over += by > 0 ? 1 : 0;
            }
        }
        assertTrue(over > 200 && over < 800, over + " of them over it");
    }

    @Test
    void whatIsAllOnOneSideIsLeftWhole() {
        final Flat high = piece.from(new Spot(0, -500, 0));
        assertEquals(1, new Above(land).of(List.of(high)).size());
        assertEquals(List.of(), new Above(land).under(List.of(high)));
    }
}
