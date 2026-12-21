package melons.innocent.demos.roads.ride;

import melons.innocent.maps.aotai.road.RidgeGroundworks;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;

/** The Ao-Tai road as it is ridden, there and back. */
record Ridge() {

    /** Its heights over the sea. */
    Ridable road() {
        return road(0);
    }

    /** On a land whose height of nothing is {@code datum} centimetres over the sea. */
    Ridable road(final double datum) {
        final MapWorks map = new MapWorks(new RidgeRoads().map());
        return new Ridable(map, map.courses(RidgeRoads.NAME).getFirst(), new Works(new RidgeGroundworks().all()),
                datum, 100);
    }
}
