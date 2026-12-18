package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.List;

/**
 * How far a line laid strays from all the map has of a road, each from the other: the line from the map's, and the
 * map's places from the line, so that neither a corner cut nor a way round goes unseen. Its ends are left out, where
 * it lies in the lanes of the roads it leaves and joins and not where the map has it.
 *
 * @param real the road as the map has it, its edge
 * @param ends how much of either end is left out, at most
 */
record Straying(Trace real, double ends) implements StatelessFunctionalObject {

    /** How far apart the line is looked at. */
    private static final double LOOK = 500;
    /** How much of a road either end is, at most. */
    private static final double THIRD = 3;
    /** How many times as long as the real one a line is that goes another way. */
    private static final double LONGER = 1.25;

    /** How far {@code line} is off at its worst. */
    double worst(final Alignment line) {
        final List<Trace.Place> whole = real.places();
        final double length = line.road().length();
        final double out = Math.min(ends, length / THIRD);
        final List<Trace.Place> laid = new ArrayList<>();
        double worst = 0;
        for (double s = 0; s < length + LOOK; s += LOOK) {
            final double on = Math.min(s, length);
            final Pose at = line.at(on);
            final Trace.Place place = new Trace.Place(at.x(), at.z());
            laid.add(place);
            worst = on >= out && on <= length - out ? Math.max(worst, off(place, whole)) : worst;
        }
        for (final Trace.Place place : whole) {
            if (place.from(whole.getFirst()) > out && place.from(whole.getLast()) > out) {
                worst = Math.max(worst, off(place, laid));
            }
        }
        // one that goes round and round on its way is never far from it, but a good deal longer
        return length > LONGER * real.length() ? Math.max(worst, length - real.length()) : worst;
    }

    /** How far a place is from a line through others. */
    private double off(final Trace.Place place, final List<Trace.Place> line) {
        double least = Double.POSITIVE_INFINITY;
        for (int k = 1; k < line.size(); k++) {
            final Trace.Place a = line.get(k - 1);
            final double x = line.get(k).x() - a.x();
            final double z = line.get(k).z() - a.z();
            final double on = Math.clamp(((place.x() - a.x()) * x + (place.z() - a.z()) * z)
                    / Math.max(1, x * x + z * z), 0, 1);
            least = Math.min(least, Math.hypot(place.x() - a.x() - on * x, place.z() - a.z() - on * z));
        }
        return least;
    }
}
