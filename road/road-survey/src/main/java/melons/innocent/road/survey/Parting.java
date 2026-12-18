package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;

/**
 * What parts places where streets meet: an expressway. Streets meet on either side of one, by its side roads, and
 * however near the two places are they are not one, as no junction has an expressway through it.
 */
final class Parting {

    private static final double EVERY = 1_000;

    private final List<double[]> along = new ArrayList<>();

    Parting(final Layout layout) {
        layout.network().roads().stream().filter(road -> road.asked()
                instanceof CommonRoad.Expressway).forEach(road -> {
            final Alignment line = layout.lines().get(road.name());
            final int steps = (int) Math.ceil(line.road().length() / EVERY);
            for (int k = 0; k < steps; k++) {
                final Pose one = line.at(line.road().length() * k / steps);
                final Pose next = line.at(line.road().length() * (k + 1) / steps);
                along.add(new double[] {one.x(), one.z(), next.x(), next.z()});
            }
        });
    }

    /** Whether one goes between the place at {@code x} and {@code z} and the other. */
    boolean between(final double x, final double z, final double otherX, final double otherZ) {
        return along.stream().anyMatch(part -> side(part[0], part[1], part[2], part[3], x, z) * side(part[0], part[1],
                part[2], part[3], otherX, otherZ) < 0 && side(x, z, otherX, otherZ, part[0], part[1]) * side(x, z,
                        otherX, otherZ, part[2], part[3]) <= 0);
    }

    /** Whether one goes through {@code junction}, between its middle and a mouth of it. */
    boolean through(final Junction junction) {
        return junction.mouths().stream().map(junction::pose).anyMatch(mouth -> between(junction.x(), junction.z(),
                mouth.x(), mouth.z()));
    }

    private double side(final double x, final double z, final double toX, final double toZ, final double ofX,
                        final double ofZ) {
        return (toX - x) * (ofZ - z) - (toZ - z) * (ofX - x);
    }
}
