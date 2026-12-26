package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.mapping.Carriageways;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.survey.Knitting;
import melons.innocent.road.tracing.Trace;
import melons.innocent.road.tracing.Traced;
import melons.innocent.road.tracing.Tracer;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * The slip roads between the 2nd Ring and Chang'an Avenue, and as much of the streets beside the ring as they come by:
 * which they are, and where they come out and begin that the map's roads do not say. Streets are known by where they
 * are and which way they go there, as what they are called by number may change.
 *
 * @param layout the roads
 */
record Links(Layout layout) implements Scalar {

    private static final double METRE = 100;
    /** The avenue's four roads over the ring, each from a junction in the city or to it. */
    private static final String WEST_IN = "复兴门外大街 1";
    private static final String WEST_OUT = "复兴门外大街 2";
    private static final String EAST_IN = "建国门桥 2";
    private static final String EAST_OUT = "建国门桥 1";
    /** Those of them that pass over the ring on the level, with their slip roads. */
    static final Set<String> LEVEL = Set.of(WEST_IN, WEST_OUT);
    private static final List<String> WHOLE = List.of("slip 261", "slip 19", "slip 164", "slip 111", "slip 90",
            "slip 231", "slip 107", "slip 192", "slip 43", "slip 94", "slip 81", "slip 49", "slip 194");
    /** What the map has of the way from the avenue round onto the ring going south, and no road was made of. */
    private static final String MISSING = "slip 19 on";
    private static final Trace LEFT_OUT = new Trace(List.of(new Trace.Place(-339_200, 9_900), new Trace.Place(-339_400,
            8_100), new Trace.Place(-339_700, 6_600), new Trace.Place(-340_600, 5_700), new Trace.Place(-341_500,
                    5_100), new Trace.Place(-342_600, 4_400), new Trace.Place(-343_300, 3_600), new Trace.Place(
                            -343_600, 2_600)));

    /** Them all put to {@code knitting}, which has the ring and the avenue. */
    void knitted(final Knitting knitting) {
        WHOLE.forEach(knitting::with);
        knitting.with(missing()).with("slip 6", 0, 32_500);
        // the streets beside the ring, as far as slip roads come from them or to them
        final String northWest = along(knitting, -3_388, 900, -3_416, 387);
        along(knitting, -3_376, 372, -3_361, 900);
        final String southWest = along(knitting, -3_440, 51, -3_400, -430);
        along(knitting, -3_297, -440, -3_336, 20);
        final String southEast = along(knitting, 3_391, -72, 3_402, -410);
        knitting.joining("slip 261", northWest).leaving("slip 19", northWest).joining("slip 19", WEST_IN)
                .joining("slip 111", WEST_IN).leaving("slip 90", WEST_OUT).leaving("slip 107", WEST_OUT, -2_000)
                .joining("slip 107", "slip 19").leaving(MISSING, "slip 19").joining(MISSING, southWest)
                .joining("slip 94", EAST_IN).leaving("slip 81", EAST_OUT, 1_000)
                .leaving("slip 6", "2nd Ring 2").joining("slip 6", southEast);
    }

    private Road missing() {
        final Traced traced = new Tracer((one, other) -> one == other ? 0 : 1_000, METRE).traced(LEFT_OUT);
        final Carriageways lanes = new Carriageways(Rings.BEIJING.keeps(), METRE / 2);
        return new Road(MISSING, new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_20), new Given.Derived<>(),
                new Given.Derived<>(), lanes.strips(1), new End.Placed(traced.start()), new End.Free(), traced.pieces()
                .stream().map(piece -> new Section(piece.length(), lanes.laid(1, 1)).bending(piece.bend())).toList(),
                List.of(), List.of());
    }

    /**
     * The street that goes from about the one place to the other, in metres: what it is called; and as much of
     * it put to the others, if it is not with them yet.
     */
    private String along(final Knitting knitting, final double x, final double z, final double toX, final double toZ) {
        final String street = layout.network().roads().stream().filter(road -> !(road.asked()
                instanceof CommonRoad.Slip) && !(road.asked() instanceof CommonRoad.Expressway)).map(Road::name)
                .filter(road -> nearest(road, x, z) < nearest(road, toX, toZ)).min(Comparator.comparingDouble(road ->
                        Math.max(off(road, x, z), off(road, toX, toZ)))).orElseThrow();
        if (!knitting.has(street)) {
            knitting.with(street, nearest(street, x, z), nearest(street, toX, toZ));
        }
        return street;
    }

    private double off(final String road, final double x, final double z) {
        final Pose at = layout.lines().get(road).at(nearest(road, x, z));
        return Math.hypot(at.x() - x * METRE, at.z() - z * METRE);
    }

    private double nearest(final String road, final double x, final double z) {
        final Alignment line = layout.lines().get(road);
        double best = 0;
        double near = Double.POSITIVE_INFINITY;
        for (double s = 0; s <= line.road().length(); s += METRE) {
            final double far = Math.hypot(line.at(s).x() - x * METRE, line.at(s).z() - z * METRE);
            if (far < near) {
                near = far;
                best = s;
            }
        }
        return best;
    }
}
