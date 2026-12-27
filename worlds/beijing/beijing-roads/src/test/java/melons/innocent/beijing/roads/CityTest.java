package melons.innocent.beijing.roads;

import melons.innocent.road.design.Area;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The old city's streets end at junctions where they meet. */
@Tag("slow")
class CityTest {

    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final MappedRoads city = new Rings().city();
    private final Network network = city.network();

    /** Chang'an Avenue's by the names they are known by, as many ways as each has; and all the others. */
    @Test
    void theAvenuesJunctions() {
        assertEquals(List.of(), network.problems());
        assertEquals(Map.of("金融大街路口", 3, "闹市口", 4, "西单", 4, "广场西侧路口", 3, "广场东侧路口", 3, "东单", 4,
                "北京站口", 4), network.junctions().stream().filter(junction -> new Rings().junctions().containsKey(junction
                .name())).collect(Collectors.toMap(Junction::name, junction ->
                junction.arms().size())));
        assertEquals(76, network.junctions().size());
    }

    // known to fail: 107 faults in the old city's junctions
    @Tag("failing")
    @Test
    void eachRoadAtItsMouthAndNothingWrongInThem() {
        final Layout layout = new Layout(network, standards);
        assertTrue(layout.arrived().stream().allMatch(one -> one.off() < 1), layout.arrived().toString());
        assertEquals(List.of(), new Soundness(standards).faults(network).stream().filter(fault -> Set.of(
                Fault.Kind.CORNER, Fault.Kind.FOLDED, Fault.Kind.ASTRAY, Fault.Kind.WITHIN).contains(fault.kind()))
                .map(Fault::said).toList());
        assertTrue(network.junctions().stream().mapToInt(junction -> new Area(layout, junction).passages().size())
                .sum() > 1_500);
    }

    /** Written and read again it is the same. */
    @Test
    void keptAsItIs() {
        final List<String> lines = new Rings().written(city);
        assertEquals(lines, new Rings().written(new Rings().second(lines)));
        assertEquals(city.junctions(), new Rings().second(lines).junctions());
    }
}
