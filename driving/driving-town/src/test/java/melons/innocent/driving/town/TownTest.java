package melons.innocent.driving.town;

import melons.innocent.road.design.Area;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The made-up streets are sound, each ending at a junction, of three ways to six. */
class TownTest {

    private final Town town = new Town();
    private final Network network = town.network();
    private final Layout layout = new Layout(network, town.standards());

    @Test
    void streetsBetweenJunctionsOfThreeWaysToSix() {
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), new Soundness(town.standards()).faults(network).stream().map(Fault::said).toList());
        assertEquals(List.of(4, 3, 5, 6), network.junctions().stream().map(Junction::arms).map(List::size).toList());
        assertEquals(194, network.junctions().stream().mapToInt(junction -> new Area(layout, junction).passages()
                .size()).sum());
        assertTrue(layout.arrived().size() == network.roads().size() && layout.arrived().stream().allMatch(one ->
                one.off() < 0.1 && Math.abs(one.aside()) < 0.01), layout.arrived().toString());
    }
}
