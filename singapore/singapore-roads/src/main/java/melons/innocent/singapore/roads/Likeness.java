package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.List;

/**
 * How near a road of the map lies to the real one: its line, as its rules ease it, against every place the real line
 * was mapped at.
 *
 * @param standards what the roads are built to
 */
public record Likeness(Standards standards) implements StatelessFunctionalObject {

    /** How far apart the line is looked at, and how far from where it should be a place is looked for. */
    private static final double LOOK = 1_000;
    private static final double NEAR = 10_000;

    /** {@code mapped}'s line, as {@code network}'s standards have it. */
    public Alignment line(final Mapped mapped, final Network network) {
        return new Alignment(new Worked(mapped.road(), standards.rules(mapped.road().asked(),
                network.over(mapped.road())).orElseThrow()), mapped.start());
    }

    /** How far each place of the real line is off {@code line}, in centimetres. */
    public List<Double> misses(final Mapped mapped, final Alignment line) {
        final double length = line.road().length();
        final int steps = (int) Math.max(1, Math.ceil(length / LOOK));
        final List<Pose> along = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            along.add(line.at(length * k / steps));
        }
        final double[] stations = mapped.real().stations();
        final double scale = length / mapped.real().length() / (length / steps);
        final int near = (int) Math.ceil(NEAR / (length / steps));
        final List<Double> misses = new ArrayList<>();
        for (int k = 0; k < stations.length; k++) {
            final int middle = (int) (stations[k] * scale);
            misses.add(nearest(mapped.real().places().get(k), along, Math.max(0, middle - near),
                    Math.min(steps, middle + near)));
        }
        return misses;
    }

    private double nearest(final Trace.Place place, final List<Pose> along, final int from, final int to) {
        double least = Double.POSITIVE_INFINITY;
        for (int k = from; k < to; k++) {
            final Pose a = along.get(k);
            final double x = along.get(k + 1).x() - a.x();
            final double z = along.get(k + 1).z() - a.z();
            final double t = Math.clamp(((place.x() - a.x()) * x + (place.z() - a.z()) * z) / (x * x + z * z), 0, 1);
            least = Math.min(least, Math.hypot(place.x() - a.x() - t * x, place.z() - a.z() - t * z));
        }
        return least;
    }
}
