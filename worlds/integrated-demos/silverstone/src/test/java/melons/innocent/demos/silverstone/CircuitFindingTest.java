package melons.innocent.demos.silverstone;

import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.maps.silverstone.SilverstoneCircuit;
import melons.innocent.road.sections.Works;
import melons.innocent.road.sections.listed.ListedRoads;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.tracing.Trace;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The circuit against the map it was found along and the land it lies on: passed over where those are not had. */
class CircuitFindingTest {

    private final CircuitFinding finding = new CircuitFinding();

    private List<Pose> middle() {
        final Works works = new SilverstoneCircuit().map().sections().getFirst().section().works();
        return works.path(works.ways().getFirst(), 100);
    }

    @Test
    void itLiesAlongTheMapsLine() {
        Assumptions.assumeTrue(finding.had(), "the map of its ways has not been fetched");
        final List<Pose> middle = middle();
        for (final Trace.Place place : finding.mapped().places()) {
            final double off = middle.stream().mapToDouble(at -> Math.hypot(at.x() - place.x(), at.z() - place.z()))
                    .min().orElseThrow();
            assertTrue(off < 260, place + " is " + off + " cm off");
        }
    }

    @Test
    void itLiesOnTheLandAsThatIsMeasured() {
        Assumptions.assumeTrue(new KeptLand(new SilverstoneLand().place()).had(), "its leaves have not been filled");
        final RealLand land = new SilverstoneLand().measured();
        final double datum = land.heights().base() * 100;
        final double[] off = middle().stream().mapToDouble(at -> Math.abs(datum + land.shape().high(at.x(), at.z())
                - at.up())).sorted().toArray();
        System.out.printf("off the land by %.2f m half the way, %.2f nine tenths, %.2f at most%n", off[off.length / 2]
                / 100, off[off.length * 9 / 10] / 100, off[off.length - 1] / 100);
        assertTrue(off[off.length * 9 / 10] < 75, "nine tenths of it within " + off[off.length * 9 / 10] + " cm");
        assertTrue(Arrays.stream(off).max().orElseThrow() < 400);
    }

    @Test
    @Tag("slow")
    void whatIsWrittenIsWhatIsFound() {
        Assumptions.assumeTrue(finding.had() && new KeptLand(new SilverstoneLand().place()).had(),
                "its files are not had");
        final Map<String, String> texts = finding.texts(finding.cut());
        final SilverstoneCircuit circuit = new SilverstoneCircuit();
        assertEquals(circuit.map(), new ListedRoads(texts.get(SilverstoneCircuit.PAGE), texts.get(
                SilverstoneCircuit.SECTIONS)).map(circuit.classes()));
    }
}
