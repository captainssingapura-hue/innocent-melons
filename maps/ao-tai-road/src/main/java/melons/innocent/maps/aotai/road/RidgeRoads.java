package melons.innocent.maps.aotai.road;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Given;

import java.util.List;
import java.util.stream.Stream;

/**
 * The road along the ridge as it is specified so far: both carriageways from its west end, by 鳌山, to its first
 * ramp, and down round that. One road, its two carriageways two rows of sections. Nothing here knows the land: what is
 * said was chosen with it in mind, and is kept.
 */
public record RidgeRoads() implements StatelessFunctionalObject {

    /** What the road is called. */
    public static final String NAME = "Ao-Tai Road";
    private static final String RAMP = " round ramp 1";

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

    /** The carriageway going east or west, the way it goes: along the mountain, and round the ramp. */
    public List<Trace> along(final boolean westbound) {
        final Trace mountain = (westbound ? westbound() : eastbound()).trace(ramp());
        final Trace round = ramp().wound(mountain.name() + RAMP, westbound);
        return westbound ? List.of(round, mountain) : List.of(mountain, round);
    }

    /** All of it, in sections: those round a ramp of the class that winds. */
    public RoadMap map() {
        final Owned.Owner road = new Owned.Owner.OfRoad(NAME);
        return new RoadMap(List.of(new Road(NAME, RidgeRoad.ALONG)), List.of(), Stream.of(false, true).flatMap(way ->
                along(way).stream()).flatMap(trace -> trace.cut(List.of(), road).sections().stream().map(one -> trace
                        .name().endsWith(RAMP) ? new Owned(one.section(), road, new Given.Stated<>(RidgeRoad.WINDING))
                        : one)).toList());
    }
}
