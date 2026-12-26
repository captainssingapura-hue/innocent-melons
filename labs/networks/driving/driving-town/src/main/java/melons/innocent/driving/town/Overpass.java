package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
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

    /** {@code network}, its street said to pass over each road its ways cross that is said to pass over nothing yet. */
    Network over(final Network network) {
        final Crossed crossed = new Crossed(new Layout(network, standards));
        final List<Separation> over = new ArrayList<>(network.separations());
        for (final String way : List.of(street + " 1", street + " 2")) {
            for (final Road road : network.roads()) {
                final boolean said = over.stream().anyMatch(one -> one.upper().equals(road.name()) && one.lower()
                        .equals(way) || one.upper().equals(way) && one.lower().equals(road.name()));
                if (!road.name().startsWith(street + " ") && !said) {
                    over.addAll(new Over(way, road.name()).separations(crossed.crossings(way, road.name()).stream()
                            .map(at -> at[0]).toList()));
                }
            }
        }
        return new Network(network.governed(), network.roads(), network.junctions(), network.forks(), over,
                network.landmarks());
    }

    /**
     * One road passing over another, each time they cross: called as they are, where once; and where more often, each
     * with about where it is along the one over.
     *
     * @param upper the one over, by name
     * @param lower the one under
     */
    record Over(String upper, String lower) implements Scalar {

        /** It, {@code along} saying how far along the one over each crossing is. */
        List<Separation> separations(final List<Double> along) {
            return along.stream().map(at -> along.size() == 1 ? new Separation(upper + " over " + lower, upper,
                    lower, new Given.Derived<>(), new Given.Derived<>()) : new Separation(String.format(Locale.ROOT,
                            "%s over %s at %.0f m", upper, lower, at / 100), upper, lower, new Given.Stated<>(at),
                            new Given.Derived<>())).toList();
        }
    }
}
