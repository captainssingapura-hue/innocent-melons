package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.mapping.Carriageways;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Has streets that begin from a slip road begin no wider than that is, and widen from there: a map says how many lanes
 * a street has and not where they begin, and all of them at once have no room beside what the slip road runs along.
 */
record Widening() implements StatelessFunctionalObject {

    /** How far on from where it begins one has all its lanes, in centimetres. */
    private static final double FULL = 6_000;

    Network widening(final Network network) {
        return new Network(network.governed(), network.roads().stream().map(road -> leaves(network, road).map(off ->
                narrow(road, lanes(off.sections().getFirst()))).orElse(road)).toList(), network.junctions(), network
                        .forks(), network.separations(), network.landmarks());
    }

    /** The slip road {@code road} begins from, if it is a street that does, and wider. */
    private Optional<Road> leaves(final Network network, final Road road) {
        return road.asked() instanceof CommonRoad.Slip || road.asked() instanceof CommonRoad.Expressway
                || !(road.start() instanceof End.Gate(final String piece, final String gate)) ? Optional.empty()
                : network.fork(piece).map(Fork::road).flatMap(network::road).filter(off -> off.asked()
                        instanceof CommonRoad.Slip && lanes(off.sections().getFirst()) < lanes(road.sections()
                                .getFirst()));
    }

    private Road narrow(final Road road, final int lanes) {
        final Carriageways across = new Carriageways(Rings.BEIJING.keeps(), (CommonRoad) road.asked());
        final List<Laid> laid = across.laid(lanes, road.strips().count() - 2);
        final List<Section> sections = new ArrayList<>();
        double gone = 0;
        for (final Section section : road.sections()) {
            final double length = section.length().or(0.0);
            final double narrow = Math.clamp(FULL - gone, 0, length);
            if (narrow > 0) {
                sections.add(section.then(narrow).across(laid));
            }
            if (narrow < length) {
                sections.add(section.then(length - narrow));
            }
            gone += length;
        }
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), road.start(),
                road.finish(), sections, road.crossings(), road.carried());
    }

    private int lanes(final Section section) {
        return (int) section.laid().stream().filter(strip -> strip.wide() > 0).count() - 2;
    }
}
