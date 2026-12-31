package melons.innocent.maps.pragser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.foot.Footpath;
import melons.innocent.road.standard.foot.FootpathStandard;
import org.junit.jupiter.api.Test;

/** The path round the lake as it is written down, by itself: nothing here knows its land. */
class LakePathTest {

    private static final double METRE = 100;

    private final LakePath path = new LakePath();
    private final Trace trace = path.trace();

    private List<List<Pose>> edges() {
        final Lengthwise works = (Lengthwise) trace.whole().works();
        return works.lines(METRE, 0, works.length());
    }

    @Test
    void itGoesRoundTheLakeAndEndsWhereItBegins() {
        assertEquals(3_500, trace.length() / METRE, 200, "the way round is told to be about three and a half km");
        for (final List<Pose> edge : edges()) {
            assertEquals(0, Math.hypot(edge.getFirst().x() - edge.getLast().x(), edge.getFirst().z() - edge.getLast()
                    .z()), 1);
            assertEquals(edge.getFirst().up(), edge.getLast().up(), 1);
        }
    }

    @Test
    void itIsNowhereSteeperThanAFootpathMayBe() {
        final double steepest = new FootpathStandard().rules(new Footpath(Footpath.Surface.GRAVEL)).falls().steepest();
        for (final List<Pose> edge : edges()) {
            for (int k = 1; k < edge.size(); k++) {
                final Pose from = edge.get(k - 1);
                final Pose to = edge.get(k);
                final double along = Math.hypot(to.x() - from.x(), to.z() - from.z());
                // the inner edge of a bend is shorter than the path is
                assertTrue(Math.abs(to.up() - from.up()) <= steepest / 100 * Math.max(METRE, along) * 1.02, k + " m");
            }
        }
    }

    @Test
    void allOfItIsSupportedByWhatIsWrittenDownForIt() {
        assertEquals(List.of(), path.laid(0).problems());
    }

    @Test
    void itIsWrittenAsItIsRead() {
        final List<String> written = new PathText().written(path).lines().toList();
        assertEquals(path.corners().size() + path.heights().size(), written.size());
        assertEquals("corner -1878.23 2106.87", written.getFirst());
    }
}
