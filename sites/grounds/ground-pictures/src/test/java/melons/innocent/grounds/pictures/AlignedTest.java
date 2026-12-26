package melons.innocent.grounds.pictures;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A building looked for near a spot by its walls, the way it lies being known. */
class AlignedTest {

    private static final double TURN = Math.toRadians(20);

    /** A hall 30 m by 16 m, turned 20 degrees, grey on brown ground; or nothing but the ground. */
    private Seen ground(final boolean hall) {
        return (east, north) -> {
            final double along = east * Math.cos(TURN) + north * Math.sin(TURN);
            final double aside = -east * Math.sin(TURN) + north * Math.cos(TURN);
            return hall && Math.abs(along) <= 15 && Math.abs(aside) <= 8 ? 0x8c96a0 : 0x6e5a46;
        };
    }

    @Test
    void aHallIsFoundFromASpotBesideItWhenTheWayItLiesIsKnown() {
        // the spot is 12 m beyond the hall's side and 6 m along from its middle: on the ground, not on its roof
        final double east = 6 * Math.cos(TURN) - 20 * Math.sin(TURN);
        final double north = 6 * Math.sin(TURN) + 20 * Math.cos(TURN);
        final Optional<List<double[]>> found = new Aligned(ground(true)).near(east, north, Math.cos(TURN), Math.sin(
                TURN));
        assertTrue(found.isPresent());
        double twice = 0;
        for (int at = 0; at < 4; at++) {
            final double[] here = found.get().get(at);
            final double[] next = found.get().get((at + 1) % 4);
            twice += here[0] * next[1] - next[0] * here[1];
            assertTrue(Math.hypot(here[0], here[1]) < 19.5, "a corner within reach of the hall's own");
        }
        assertEquals(30 * 16, Math.abs(twice) / 2, 70, "the ground it takes");
    }

    @Test
    void nothingIsFoundWhereNothingStands() {
        assertTrue(new Aligned(ground(false)).near(3, 4, Math.cos(TURN), Math.sin(TURN)).isEmpty());
    }
}
