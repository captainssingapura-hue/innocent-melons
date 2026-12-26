package melons.innocent.beijing.roads;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The 2nd Ring and the streets that cross it, as high as they are kept: each over the other as the map has them. */
@Tag("slow")
class RaisedTest {

    /** The least between two roads over each other: headroom, and a deck. */
    private static final double CLEAR = 570;

    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final Network network = new Rings().raised();
    private final Layout layout = new Layout(network, standards);

    @Test
    void nothingWrongBetweenThem() {
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), new Soundness(standards).faults(network));
    }

    /** Where each passes over the other there is room for a lorry under it. */
    @Test
    void roomUnderEachBridge() {
        assertEquals(90, network.separations().size());
        assertEquals(List.of(), network.separations().stream().filter(over -> room(over) < CLEAR).map(over ->
                over.upper() + " over " + over.lower() + " by " + room(over)).toList());
    }

    /** It goes down under the streets at the old gates, and over them at others; the map says which. */
    @Test
    void underTheStreetsAtTheGatesAndOverThemElsewhere() {
        final Set<String> over = network.separations().stream().map(Separation::upper).collect(Collectors.toSet());
        for (final String gate : List.of("安定门桥 1", "朝阳门桥 1", "复兴门桥 1", "建国门桥 1")) {
            assertTrue(over.contains(gate), gate);
        }
        assertTrue(network.separations().stream().anyMatch(one -> one.upper().equals("2nd Ring 1") && one.lower()
                .startsWith("鼓楼外大街")));
        for (final String road : List.of("2nd Ring 1", "2nd Ring 2")) {
            final Alignment line = layout.lines().get(road);
            double lowest = 0;
            double highest = 0;
            for (double s = 0; s < line.road().length(); s += 1_000) {
                lowest = Math.min(lowest, line.at(s).up());
                highest = Math.max(highest, line.at(s).up());
            }
            assertTrue(lowest < -500 && lowest > -600 && highest > 600 && highest < 700, lowest + " to " + highest);
        }
    }

    /** How much higher the one is than the other, where the other's line comes nearest the place said. */
    private double room(final Separation over) {
        final Alignment upper = layout.lines().get(over.upper());
        final Alignment lower = layout.lines().get(over.lower());
        final Pose at = upper.at(over.near().or(0.0));
        double least = Double.POSITIVE_INFINITY;
        double up = 0;
        for (double s = 0; s <= lower.road().length(); s += 500) {
            final Pose there = lower.at(s);
            final double off = Math.hypot(there.x() - at.x(), there.z() - at.z());
            if (off < least) {
                least = off;
                up = there.up();
            }
        }
        return at.up() - up;
    }
}
