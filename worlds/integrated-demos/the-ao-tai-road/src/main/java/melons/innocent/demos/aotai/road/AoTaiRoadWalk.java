package melons.innocent.demos.aotai.road;

import melons.innocent.demos.roads.RoadWalk;
import melons.innocent.grounds.works.Outing;
import melons.innocent.maps.aotai.road.RidgeRoads;

import java.io.IOException;

/** The Ao-Tai ridge with the road along it, walked and flown over, its map beside. */
public final class AoTaiRoadWalk {

    public static void main(final String[] args) throws IOException {
        new AoTaiRoadWalk().outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        return new RoadWalk(new AoTaiRoadBase().base(), new RidgeRoads().map(), "The Ao-Tai road").outing();
    }
}
