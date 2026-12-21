package melons.innocent.demos.roads.ride;

import melons.innocent.maps.aotai.road.RidgeGroundworks;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;

/** The Ao-Tai road as it is ridden, there and back, its heights over the sea. */
record Ridge() {

    Ridable road() {
        final MapWorks map = new MapWorks(new RidgeRoads().map());
        return new Ridable(map, map.courses(RidgeRoads.NAME).getFirst(), new Works(new RidgeGroundworks().all()), 0,
                100);
    }
}
