package melons.innocent.driving.town;

import melons.innocent.driving.roads.Guide;
import melons.innocent.driving.roads.Trial;
import melons.innocent.road.design.Area;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Passage;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.tiles.Roads;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The made-up streets sound, and every way through every junction of theirs driven with nobody at the wheel. */
class TownTest {

    private static final double KMH = 100 / 3.6;
    /** How much of the road before a junction is driven, over to the lane it is left by; and of the one after it. */
    private static final double BEFORE = 12_000;
    private static final double AFTER = 4_000;
    private static final double LONG = 120;

    private final Town town = new Town();
    private final Network network = town.network();
    private final Layout layout = new Layout(network, town.standards());

    @Test
    void streetsBetweenJunctionsOfThreeWaysToSix() {
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), new Soundness(town.standards()).faults(network).stream().map(Fault::said).toList());
        assertEquals(List.of(4, 3, 5, 6), network.junctions().stream().map(Junction::arms).map(List::size).toList());
        assertTrue(layout.arrived().size() == network.roads().size() && layout.arrived().stream().allMatch(one ->
                one.off() < 0.1 && Math.abs(one.aside()) < 0.01), layout.arrived().toString());
    }

    /** From every lane to every other street's every lane, on the ground all the way. */
    @Test
    void everyWayThroughDriven() {
        final Trial trial = new Trial(new Roads(layout));
        final List<Passage> passages = network.junctions().stream().flatMap(junction -> new Area(layout, junction)
                .passages().stream()).toList();
        assertTrue(passages.size() == 194, passages.size() + " ways through");
        assertEquals("", passages.parallelStream().map(passage -> {
            final double length = layout.lines().get(passage.from().road()).road().length();
            final Trial.Run run = trial.driven(List.of(new Guide.Leg(passage.from().road(), Math.max(0, length
                    - BEFORE), length), new Guide.Leg(passage), new Guide.Leg(passage.to().road(), 0, AFTER)), 50 * KMH,
                    LONG);
            return run.there() && run.off() < 120 && run.over() < 10 ? "" : passage.from().road() + " " + passage.lane()
                    .name() + " to " + passage.to().road() + " " + passage.onto().name() + ": " + run;
        }).filter(said -> !said.isEmpty()).sorted().collect(Collectors.joining("\n")));
    }
}
