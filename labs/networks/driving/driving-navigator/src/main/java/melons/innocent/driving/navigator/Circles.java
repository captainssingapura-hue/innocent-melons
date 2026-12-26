package melons.innocent.driving.navigator;

import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.RightOfWay;
import melons.innocent.road.spec.Road;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The roads that go round roundabouts, from one of a roundabout's junctions to the next: between two junctions said to
 * have traffic go round them; or between two where those coming in by the streets give way to it, and from which,
 * going on so, junction to junction, the way comes round to it again. Made once, and then only read.
 */
final class Circles {

    /** How many junctions round a roundabout has, at most. */
    private static final int MOST = 12;

    private final Network network;
    private final Set<String> roads = new HashSet<>();

    Circles(final Network network) {
        this.network = network;
        for (final Road road : network.roads()) {
            if (round(road.start()) && round(road.finish()) || comesRound(road)) {
                roads.add(road.name());
            }
        }
    }

    /** Whether {@code road} goes round a roundabout. */
    boolean round(final String road) {
        return roads.contains(road);
    }

    /** Whether {@code junction} is on a roundabout: one of those its roads go round to and from. */
    boolean on(final String junction) {
        return network.roads().stream().filter(road -> roads.contains(road.name())).anyMatch(road -> at(road.start(),
                junction) || at(road.finish(), junction));
    }

    /** The names of the roads that go round, all of them. */
    Set<String> all() {
        return Collections.unmodifiableSet(roads);
    }

    private boolean comesRound(final Road road) {
        Optional<Road> next = Optional.of(road);
        for (int k = 0; k < MOST && next.isPresent(); k++) {
            next = next(next.get());
            if (next.isPresent() && next.get().equals(road)) {
                return true;
            }
        }
        return false;
    }

    /** The one road on from {@code road} that goes first at both its ends, if there is just one. */
    private Optional<Road> next(final Road road) {
        if (!first(road.start()) || !first(road.finish()) || !(road.finish() instanceof End.Gate gate)) {
            return Optional.empty();
        }
        final List<Road> on = network.roads().stream().filter(other -> other.start() instanceof End.Gate from
                && from.piece().equals(gate.piece()) && first(other.start()) && first(other.finish())).toList();
        return on.size() == 1 ? Optional.of(on.getFirst()) : Optional.empty();
    }

    /** Whether {@code end} is at a junction where those coming in by other arms give way to whoever is at it. */
    private boolean first(final End end) {
        if (!(end instanceof End.Gate gate)) {
            return false;
        }
        final Optional<Junction> junction = network.junction(gate.piece());
        return junction.flatMap(it -> it.rightOfWay().stated()).filter(RightOfWay.GiveWay.class::isInstance)
                .map(RightOfWay.GiveWay.class::cast).map(give -> !give.arms().contains(junction.get().arm(gate.gate())
                        .orElseThrow().name())).orElse(false);
    }

    private boolean round(final End end) {
        return end instanceof End.Gate gate && network.junction(gate.piece()).flatMap(it -> it.round().stated())
                .isPresent();
    }

    private boolean at(final End end, final String junction) {
        return end instanceof End.Gate gate && gate.piece().equals(junction);
    }
}
