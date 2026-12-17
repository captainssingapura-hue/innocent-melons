package melons.innocent.beijing.roads;

import melons.innocent.road.spec.BarrierType;
import melons.innocent.road.spec.CarrierType;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.standard.defaults.Lookup;
import melons.innocent.road.standard.defaults.Place;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What is found along Beijing's roads, where no road says anything of its own. */
class BeijingDefaultsTest {

    private final BeijingDefaults beijing = new BeijingDefaults();
    private final Network network = new Rings().joined();
    private final Lookup lookup = new Lookup(network, beijing.standards());

    private BarrierType barrier(final String road, final CarrierType on) {
        return lookup.at(beijing.barriers(), new Place(road, 5_000, on)).value();
    }

    /** Nothing along a street on the ground; but something where it is on a bridge, and along the ring. */
    @Test
    void noRailsInTheCity() {
        assertEquals(BarrierType.NONE, barrier("西长安街 1-1", CarrierType.EARTH));
        assertEquals(BarrierType.CONCRETE, barrier("西长安街 1-1", CarrierType.DECK));
        assertEquals(BarrierType.RAIL, barrier("2nd Ring 1", CarrierType.EARTH));
        assertEquals(BarrierType.RAIL, barrier("slip 43", CarrierType.EARTH));
    }

    @Test
    void pavedBetweenTheTwoWays() {
        final Padding between = lookup.at(beijing.paddings(), new Place("西长安街 1-1", 5_000, CarrierType.EARTH))
                .value();
        assertEquals(Padding.Cover.PAVED, between.layers().getFirst().cover());
    }
}
