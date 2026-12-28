package melons.innocent.frame.truck.spec;

import melons.innocent.frame.existences.FrameParts;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What a body is held by: on a rigid truck alone, all along it, and bolted where its rails may be drilled. */
class BodyMountsTest {

    /** How near a flange's inner side a hole's edge may come, and how far round the biggest holes are. */
    private static final double CLEAR = 5.1;
    private static final double HOLE = 0.95;
    private final TruckFrame rigid = new TruckFrame(TruckKind.RIGID);
    private final BodyMounts body = rigid.body().orElseThrow();

    @Test
    void onlyATruckThatCarriesItsLoadHasThem() {
        assertTrue(new TruckFrame().body().isEmpty());
        assertEquals(2, body.brackets().size());
        assertEquals(5, body.plates().size());
    }

    @Test
    void allAlongItNoneFarFromTheNextAndNoFreeHoleBehindThem() {
        final List<BodyMounts.Taken> all = body.taken();
        for (int k = 1; k < all.size(); k++) {
            final double gap = all.get(k - 1).along() - all.get(k).along();
            assertTrue(gap > 50 && gap < 170, "from one to the next " + gap);
        }
        assertTrue(all.getLast().along() - rigid.back() < 50);
        assertTrue(rigid.holes().stream().noneMatch(h -> all.stream().anyMatch(t -> Math.abs(t.along() - h.along())
                < t.wide() / 2 + 1.7)));
    }

    @Test
    void boltedThroughTheWebFarEnoughFromTheFlanges() {
        final double thick = rigid.thick().of(new FrameParts.ChannelRail());
        final double top = rigid.ground() + rigid.rail().high() - thick;
        for (final BodyMounts.Fixing plate : body.plates()) {
            assertTrue(top - plate.bolts() - HOLE >= CLEAR, plate.name());
            assertTrue(plate.top() > rigid.ground() + rigid.rail().high() + 5, "up beside the sill");
        }
    }
}
