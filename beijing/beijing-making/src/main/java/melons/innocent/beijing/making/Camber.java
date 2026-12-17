package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;

/**
 * How far roads fall to the side, left unsaid: what is cut of one that was laid out says what was worked out for that,
 * and what is kept of it does not. It is worked out again for what the road is now, before it is brought to its ends,
 * as how long it goes over from bend to bend, and with that where it comes to, goes by it.
 */
record Camber() implements StatelessFunctionalObject {

    Network unsaid(final Network network) {
        return new Network(network.governed(), network.roads().stream().map(this::unsaid).toList(),
                network.junctions(), network.forks(), network.separations(), network.landmarks());
    }

    Road unsaid(final Road road) {
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), road.start(),
                road.finish(), road.sections().stream().map(section -> section.across(section.laid().stream().map(
                        strip -> new Laid(strip.wide())).toList())).toList(), road.crossings(), road.carried());
    }
}
