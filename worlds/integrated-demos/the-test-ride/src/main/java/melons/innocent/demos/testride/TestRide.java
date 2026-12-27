package melons.innocent.demos.testride;

import java.io.IOException;
import melons.innocent.demos.roads.ride.Ridable;
import melons.innocent.demos.roads.ride.Machine;
import melons.innocent.demos.roads.ride.OverRoad;
import melons.innocent.demos.roads.ride.Works;
import melons.innocent.demos.testroads.TestRoadsBase;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.testroads.TestRoads;
import melons.innocent.road.sections.MapWorks;

/** The made-up map's roads ridden on the GLM motorcycle, by way of every kind there is, back to where it began. */
public final class TestRide {

    private static final double FASTEST = 80;

    public static void main(final String[] args) throws IOException {
        new TestRide().over().alone(Machine.MOTORCYCLE).run();
    }

    /** The land with its roads, and the way by every kind of them. */
    public OverRoad over() {
        final Base base = new TestRoadsBase().base();
        final TestRoads roads = new TestRoads();
        final MapWorks map = new MapWorks(roads.map());
        return new OverRoad(base, new Ridable(map, roads.tour(map), new Works(roads.works()), base.called().datum(),
                FASTEST), "The made-up map");
    }
}
