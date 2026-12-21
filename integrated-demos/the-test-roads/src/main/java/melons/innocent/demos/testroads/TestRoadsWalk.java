package melons.innocent.demos.testroads;

import melons.innocent.demos.roads.RoadWalk;
import melons.innocent.maps.testroads.TestRoads;

import java.io.IOException;

/** The made-up map's roads on level land, walked and flown over, their map beside. */
public final class TestRoadsWalk {

    private TestRoadsWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new RoadWalk(new TestRoadsBase().base(), new TestRoads().map(), "The made-up map").walked();
    }
}
