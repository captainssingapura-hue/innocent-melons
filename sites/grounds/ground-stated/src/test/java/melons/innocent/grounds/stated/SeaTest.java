package melons.innocent.grounds.stated;

import com.example.fxsuite.vulkan.form.Mesh;
import org.junit.jupiter.api.Test;

import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where a sea reaches: a ring of high ground keeps the hollow in it dry till the sea stands over its lowest gap. */
class SeaTest {

    /** Level at 10 m, but for a ring 100 m up at 1 to 1.4 km out, with a gap at 60 m to the east, and a hollow in it. */
    private final DoubleBinaryOperator ringed = (across, along) -> {
        final double out = Math.hypot(across, along);
        if (out < 100_000) {
            return 0;
        }
        return out > 140_000 ? 1_000 : across > 0 && Math.abs(along) < 15_000 ? 6_000 : 10_000;
    };
    private final Sea sea = new Sea(ringed, 400_000, 400_000, 5_000);

    private boolean covers(final double across, final double along, final double level) {
        return sea.covers(across, along, ringed.applyAsDouble(across, along), level);
    }

    @Test
    void itCoversWhatIsLowerAndCanBeReached() {
        assertTrue(covers(-180_000, 0, 3_000), "the level ground outside");
        assertFalse(covers(-120_000, 0, 3_000), "the ring, which stands over it");
        assertFalse(covers(0, 0, 3_000), "the hollow is lower, and shut in");
    }

    @Test
    void itComesIntoAHollowByTheLowestGap() {
        assertFalse(covers(0, 0, 5_900));
        assertTrue(covers(0, 0, 6_100));
        assertFalse(covers(-120_000, 0, 6_100), "the ring stands over it still");
    }

    @Test
    void standingUnderAllTheLandItIsNowhere() {
        assertEquals(0, new SeaSheet(sea, -100).mesh().triangles());
    }

    @Test
    void itsTopIsLaidWhereItReachesAndNowhereElse() {
        final Mesh shutOut = new SeaSheet(sea, 3_000).mesh();
        final Mesh let = new SeaSheet(sea, 6_100).mesh();

        assertTrue(shutOut.points().stream().allMatch(at -> Math.hypot(at.x(), at.z()) > 125_000));
        assertTrue(let.points().stream().anyMatch(at -> Math.hypot(at.x(), at.z()) < 90_000));
        assertTrue(let.points().stream().allMatch(at -> at.y() == 0), "it is level");
    }
}
