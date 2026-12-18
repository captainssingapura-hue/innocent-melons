package melons.innocent.driving.town;

import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The made-up map is sound, every road ends where it is to, and every loop it names goes round. */
class TestMapTest {

    private final TestMap map = new TestMap();
    private final Network network = map.network();
    private final Layout layout = new Layout(network, map.standards());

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

    /** What there is of it, for whoever reads the test's output. */
    @Test
    void told() {
        final Map<Integer, Long> ways = network.junctions().stream().collect(Collectors.groupingBy(junction ->
                junction.arms().size(), TreeMap::new, Collectors.counting()));
        System.out.printf("%d roads, %.1f km; junctions by ways: %s%n", network.roads().size(), network.roads()
                .stream().mapToDouble(road -> layout.lines().get(road.name()).road().length()).sum() / 100_000, ways);
        map.loops().forEach(loop -> System.out.printf("  %s: %.0f m round%n", loop.name(), loop.length(layout)));
        assertTrue(network.junctions().stream().map(Junction::name).count() >= 10);
    }
}
