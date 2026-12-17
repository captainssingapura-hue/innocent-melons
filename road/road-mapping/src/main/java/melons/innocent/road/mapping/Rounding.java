package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.tracing.Fixed;
import melons.innocent.road.tracing.Trace;
import melons.innocent.road.tracing.Traced;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Traces a road that goes round and comes back to where it begins.
 *
 * @param tracer what traces it
 * @param road   the road a line traced makes
 */
record Rounding(Tracing tracer, Function<Traced, Road> road) implements StatelessFunctionalObject {

    /** Whatever makes a trace into a road's line, starting and finishing as is said. */
    @FunctionalInterface
    interface Tracing {

        Traced traced(Trace trace, Optional<Fixed> starts, Optional<Fixed> finish);
    }

    /** How near a road that goes round comes to where it begins, and how often that is tried at most. */
    private static final double CLOSED = 1;
    private static final int ROUNDS = 12;
    /** How much it counts to come out aside of there, for a degree, as so many centimetres. */
    private static final double TURNED = 60;

    /**
     * {@code real} traced round to where it begins, as it lies and heads there, cut open where it runs straight. By
     * what it misses that it is aimed aside, and traced again, until it comes out there.
     */
    Traced traced(final Trace real) {
        final Pose there = tracer.traced(real, Optional.empty(), Optional.empty()).start();
        Pose aim = there;
        Traced nearest = null;
        double least = Double.POSITIVE_INFINITY;
        for (int round = 0; round < ROUNDS && least > CLOSED; round++) {
            final List<Trace.Place> places = new ArrayList<>(real.places());
            places.set(places.size() - 1, new Trace.Place(aim.x(), aim.z()));
            final Traced traced = tracer.traced(new Trace(places), Optional.of(new Fixed(there, 0)),
                    Optional.of(new Fixed(aim, 0)));
            final Pose end = new Alignment(worked(road.apply(traced)),
                    traced.start()).end();
            final double off = Math.hypot(end.x() - there.x(), end.z() - there.z()) + TURNED * Math.abs(
                    Math.IEEEremainder(end.heading() - there.heading(), 360));
            if (off < least) {
                least = off;
                nearest = traced;
            }
            aim = new Pose(aim.x() + there.x() - end.x(), aim.z() + there.z() - end.z(), 0, aim.heading()
                    + Math.IEEEremainder(there.heading() - end.heading(), 360));
        }
        return nearest;
    }

    private Worked worked(final Road plain) {
        return new Worked(plain, new CommonStandard().rules((CommonRoad) plain.asked()));
    }
}
