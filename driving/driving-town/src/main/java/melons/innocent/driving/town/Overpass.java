package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A street that passes over every road it crosses, both its ways, said so in the spec: which they are found by
 * numbers, on the spec as it is drawn, so that whatever comes to lie under it later is found too.
 *
 * @param standards what the roads are built to
 * @param street    the street, by name: its ways are it with " 1" and " 2"
 */
record Overpass(Standards standards, String street) implements Scalar {

    /** How far apart along a road the places are that its line is followed by, in centimetres. */
    private static final double STEP = 1_000;

    /** {@code network}, its street said to pass over each road its ways cross that is said to pass over nothing yet. */
    Network over(final Network network) {
        final Layout layout = new Layout(network, standards);
        final List<Separation> over = new ArrayList<>(network.separations());
        for (final String way : List.of(street + " 1", street + " 2")) {
            final List<Pose> upper = places(layout.lines().get(way));
            for (final Road road : network.roads()) {
                final boolean said = over.stream().anyMatch(one -> one.upper().equals(way) && one.lower().equals(road
                        .name()));
                final List<Double> crossed = road.name().startsWith(street + " ") || said ? List.of()
                        : crosses(upper, places(layout.lines().get(road.name())));
                for (final double at : crossed) {
                    // where they cross more than once, each crossing about where it is along the one over
                    over.add(crossed.size() == 1 ? new Separation(way + " over " + road.name(), way, road.name(),
                            new Given.Derived<>(), new Given.Derived<>()) : new Separation(String.format(Locale.ROOT,
                                    "%s over %s at %.0f m", way, road.name(), at / 100), way, road.name(),
                            new Given.Stated<>(at), new Given.Derived<>()));
                }
            }
        }
        return new Network(network.governed(), network.roads(), network.junctions(), network.forks(), over,
                network.landmarks());
    }

    private List<Pose> places(final Alignment line) {
        final List<Pose> places = new ArrayList<>();
        for (double s = 0; s < line.road().length(); s += STEP) {
            places.add(line.at(s));
        }
        places.add(line.end());
        return places;
    }

    /** How far along the one line it goes across the other, each time it does. */
    private List<Double> crosses(final List<Pose> one, final List<Pose> other) {
        final List<Double> crosses = new ArrayList<>();
        for (int k = 1; k < one.size(); k++) {
            for (int j = 1; j < other.size(); j++) {
                if (across(one.get(k - 1), one.get(k), other.get(j - 1), other.get(j))) {
                    crosses.add(STEP * (k - 0.5));
                }
            }
        }
        return crosses;
    }

    private boolean across(final Pose a, final Pose b, final Pose c, final Pose d) {
        return side(a, b, c) * side(a, b, d) < 0 && side(c, d, a) * side(c, d, b) < 0;
    }

    private double side(final Pose from, final Pose to, final Pose at) {
        return Math.signum((to.x() - from.x()) * (at.z() - from.z()) - (to.z() - from.z()) * (at.x() - from.x()));
    }
}
