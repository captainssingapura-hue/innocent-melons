package melons.innocent.driving.town;

import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Network;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The made-up map is sound, its roads end where they are to, and its loops go round and drive every road. */
@Tag("slow")
class TestMapTest {

    private final TestMap map = new TestMap();
    private final Network network = map.network();
    private final Layout layout = new Layout(network, map.standards());
    private final Report report = new Report(layout, map.loops());

    @Test
    void sound() {
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), new Soundness(map.standards()).faults(network).stream().map(Fault::said).toList());
        assertTrue(layout.arrived().stream().allMatch(one -> one.off() < 1 && Math.abs(one.aside()) < 0.01),
                layout.arrived().toString());
    }

    @Test
    void everyLoopGoesRound() {
        assertEquals(List.of(), map.loops().stream().flatMap(loop -> loop.breaks(layout).stream()).toList());
    }

    @Test
    void everyRoadIsDriven() {
        assertEquals(List.of(), report.undriven());
    }

    /** What there is of it, for whoever reads the test's output, and in a file beside it. */
    @Test
    void told() throws IOException {
        final List<String> lines = report.lines();
        lines.forEach(System.out::println);
        Files.write(Path.of("target", "test-map.txt"), lines);
        assertTrue(lines.size() > map.loops().size());
    }
}
