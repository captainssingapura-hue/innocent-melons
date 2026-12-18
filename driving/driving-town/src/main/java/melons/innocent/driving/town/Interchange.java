package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Side;
import melons.innocent.road.survey.Gathering;
import melons.innocent.road.survey.RoundOver;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A roundabout over a road that goes on under it ({@link RoundOver}), the streets and ramps that come to its junctions
 * coming to them so far out from their middles.
 *
 * @param over it
 * @param far  how far out from either junction's middle what comes to it comes, at least, in centimetres
 */
record Interchange(RoundOver over, double far) implements Scalar {

    private static final double METRE = 100;
    private static final List<Side> SIDES = List.of(Side.LEFT, Side.RIGHT);

    /** Where its junctions' middles are, by their names, in metres. */
    Map<String, Sweep.Spot> places() {
        final Map<String, Sweep.Spot> places = new LinkedHashMap<>();
        SIDES.forEach(side -> {
            final Junction junction = over.junction(side, List.of());
            places.put(junction.name(), new Sweep.Spot(junction.x() / METRE, junction.z() / METRE));
        });
        return places;
    }

    /** Whether the junction called {@code name} is one of its own. */
    boolean owns(final String name) {
        return places().containsKey(name);
    }

    /** Its junction called {@code name}, {@code streets} coming to it besides its bridges. */
    Junction junction(final String name, final List<Gathering.Street> streets) {
        final Side side = SIDES.stream().filter(one -> over.junction(one, List.of()).name().equals(name)).findFirst()
                .orElseThrow();
        final Junction middle = over.junction(side, List.of());
        final Junction gathered = new Gathering(name, middle.x(), middle.z(), middle.up(), streets, far).junction();
        return over.junction(side, gathered.arms().stream().flatMap(arm -> arm.mouths().stream().map(mouth ->
                new RoundOver.Coming(arm.name(), mouth.name(), gathered.pose(mouth)))).toList());
    }

    /** Its bridges. */
    List<Road> roads() {
        return over.bridges();
    }
}
