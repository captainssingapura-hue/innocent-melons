package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Pose;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Roads that come out beside the road they join, as they may where a map was not followed closely enough, brought to
 * where they join it: each bent over there by all it is out by at its end, and the less the further back, so gently
 * that it is not seen.
 *
 * @param ends how far each such road is moved at its end, by its name
 */
record Mending(Map<String, Off> ends) implements Scalar {

    /** Over what length a road is bent, at most, in centimetres. */
    private static final double LONG = 15_000;

    /**
     * How far a road is moved at its end.
     *
     * @param x    across the map
     * @param z    and along it
     * @param from from where along the road it is bent
     * @param to   where it ends
     */
    record Off(double x, double z, double from, double to) implements Scalar {

        /** What share of it the road is moved by {@code s} along it: going over as a curve does, not at a corner. */
        double share(final double s) {
            final double on = Math.clamp((s - from) / (to - from), 0, 1);
            return on * on * (3 - 2 * on);
        }
    }

    Mending(final Layout layout) {
        this(layout.joined().stream().collect(Collectors.toMap(Layout.Joined::road, joined -> {
            final Alignment line = layout.lines().get(joined.road());
            final Pose gate = layout.forked(joined.fork()).orElseThrow().gate();
            final double length = line.road().length();
            return new Off(gate.x() - line.end().x(), gate.z() - line.end().z(), Math.max(0, length - LONG), length);
        })));
    }

    /** How far {@code road} is moved {@code s} along it, across the map. */
    double x(final String road, final double s) {
        final Off off = ends.get(road);
        return off == null ? 0 : off.x() * off.share(s);
    }

    /** And along it. */
    double z(final String road, final double s) {
        final Off off = ends.get(road);
        return off == null ? 0 : off.z() * off.share(s);
    }
}
