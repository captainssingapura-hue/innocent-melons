package melons.innocent.maps.aotai.road;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;

import java.util.List;
import java.util.stream.Stream;

/**
 * The road along the ridge as it is specified so far: both carriageways from its west end, by 鳌山, to where its
 * first ramp begins. One road, its two carriageways two rows of sections. Nothing here knows the land: what is said was
 * chosen with it in mind, and is kept.
 */
public record RidgeRoads() implements StatelessFunctionalObject {

    /** What the road is called. */
    public static final String NAME = "Ao-Tai Road";

    /** The first ramp, which both carriageways come to. */
    public Ramp ramp() {
        return new Ramp();
    }

    /** South of the crest, going east. */
    public Carriageway eastbound() {
        return new Written().read("eastbound-1.txt", "Eastbound", false);
    }

    /** North of it, going west. */
    public Carriageway westbound() {
        return new Written().read("westbound-1.txt", "Westbound", true);
    }

    /** All of it, in sections. */
    public RoadMap map() {
        final Owned.Owner road = new Owned.Owner.OfRoad(NAME);
        return new RoadMap(List.of(new Road(NAME, RidgeRoad.ALONG)), List.of(), Stream.of(eastbound(), westbound())
                .flatMap(way -> way.trace(ramp()).cut(List.of(), road).sections().stream()).toList());
    }
}
