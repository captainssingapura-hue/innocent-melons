package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The ring's roundabouts are sound, with every road that comes to them at its mouth. */
class RoundsTest {

    private final Network was = new Rings().second().network();
    private final Network with = new Rounds().chaoyangmen().network(new Network(was.governed(), Stream
            .concat(was.roads().stream(), new Rounds().missing().stream()).toList(), was.junctions(), was.forks(), was
                    .separations(), was.landmarks()));

    @Test
    void chaoyangmen() {
        assertEquals(List.of(), with.problems());
        final Layout layout = new Layout(with, new BeijingDefaults().standards());
        assertTrue(layout.arrived().stream().allMatch(one -> one.off() < 1), layout.arrived().toString());
        final List<String> its = Stream.concat(with.junctions().stream().map(Junction::name), Stream.of("朝阳门桥 1",
                "朝阳门桥 2")).toList();
        assertEquals(List.of(), new Soundness(new BeijingDefaults().standards()).faults(with).stream().filter(fault ->
                its.contains(fault.road()) || its.contains(fault.other())).map(Fault::said).toList());
        assertEquals(8, with.separations().stream().filter(over -> its.contains(over.upper())).count());
    }
}
