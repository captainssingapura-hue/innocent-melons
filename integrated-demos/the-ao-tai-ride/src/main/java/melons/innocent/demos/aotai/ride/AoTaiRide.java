package melons.innocent.demos.aotai.ride;

import java.io.IOException;
import melons.innocent.demos.aotai.road.AoTaiRoadBase;
import melons.innocent.demos.roads.ride.Ridable;
import melons.innocent.demos.roads.ride.RoadRide;
import melons.innocent.demos.roads.ride.Works;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.aotai.road.RidgeGroundworks;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;

/**
 * The Ao-Tai road ridden on the GLM motorcycle, there and back: from where it comes on at its west end to the top of
 * 拔仙台, where it turns back, and back again. The walk and the flight of the map are its own main's, left as they are.
 */
public final class AoTaiRide {

    private static final double FASTEST = 100;

    private AoTaiRide() {
    }

    public static void main(final String[] args) throws IOException {
        final Base base = new AoTaiRoadBase().base();
        final MapWorks map = new MapWorks(new RidgeRoads().map());
        new RoadRide(base, new Ridable(map, map.courses(RidgeRoads.NAME).getFirst(), new Works(new RidgeGroundworks()
                .all()), base.called().datum(), FASTEST), "The Ao-Tai road").ridden();
    }
}
