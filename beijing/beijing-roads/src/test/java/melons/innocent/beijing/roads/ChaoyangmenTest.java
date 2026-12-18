package melons.innocent.beijing.roads;

import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Network;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Chaoyangmen's roundabout over the ring, by itself, as it is kept: nothing wrong in it, the ring low under it. */
class ChaoyangmenTest {

    private final Network network = new Rings().interchange("chaoyangmen");
    private final BeijingDefaults beijing = new BeijingDefaults();

    @Test
    void nothingWrong() {
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), new Soundness(beijing.standards()).faults(network).stream().map(Fault::said).toList());
    }

    @Test
    void theRingUnderIt() {
        final Layout layout = new Layout(network, beijing.standards());
        for (final String road : List.of("2nd Ring 1", "2nd Ring 2")) {
            final double length = layout.lines().get(road).road().length();
            double least = 0;
            for (double s = 0; s < length; s += 1_000) {
                least = Math.min(least, layout.lines().get(road).at(s).up());
            }
            assertTrue(least < -350 && least > -450, road + " goes down to " + least);
        }
    }
}
