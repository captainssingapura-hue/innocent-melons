package melons.innocent.road.sections.town;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.sections.RoadMap;

import java.util.List;
import java.util.stream.Stream;

/**
 * A made-up map, all in sections, where traffic keeps right: an old town with junctions of three ways to six, a market
 * district with a roundabout, slips past the corners of one of its squares, an expressway round all of it with ramps, a
 * roundabout over it and a cloverleaf, the 2nd Ring round that, two radials out through the corners of both rings and
 * a diagonal over everything, with four stacks. No road comes to an end on it: it may be driven for ever.
 */
public record TownMap() implements StatelessFunctionalObject {

    /** It, as specified. */
    public RoadMap map() {
        final TownPlan plan = new TownPlan();
        final Laid laid = new Laid();
        final Streets streets = new Streets(plan, Stream.concat(plan.streets().stream(), plan.expressways().stream())
                .toList(), plan.ramps(), laid);
        final FirstRing ring = new FirstRing(plan, laid);
        streets.junctions();
        ring.interchange();
        streets.between(plan.streets());
        ring.first();
        new SecondRing(plan, streets, laid).laid();
        return laid.map();
    }
}
