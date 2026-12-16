package melons.innocent.road.spec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Whether what a network's pieces say of one another holds: every name one piece's, every gate there and run to once,
 * every lane a way through a junction goes by there and going that way, and none of them waiting on itself to be laid
 * out.
 *
 * @param network the network
 */
record References(Network network) {

    /** What does not hold, each said. */
    List<String> problems() {
        final List<String> problems = new ArrayList<>();
        network.names().stream().distinct().filter(n -> Collections.frequency(network.names(), n) > 1)
                .forEach(n -> problems.add("two pieces are called " + n));
        network.roads().forEach(road -> {
            problems.addAll(road.problems());
            ends(road).forEach(gate -> gate(road, gate, problems));
        });
        network.junctions().forEach(junction -> junction(junction, problems));
        network.forks().forEach(fork -> {
            met(fork.name(), fork.gate(), problems);
            on(fork.name(), fork.road(), fork.at(), problems);
        });
        network.separations().forEach(s -> List.of(s.upper(), s.lower()).stream()
                .filter(r -> network.road(r).isEmpty())
                .forEach(r -> problems.add(s.name() + " is of " + r + ", which is no road")));
        if (problems.isEmpty() && network.order().isEmpty()) {
            problems.add("its pieces go round, each waiting on another to say where it is");
        }
        return List.copyOf(problems);
    }

    private void gate(final Road road, final End.Gate gate, final List<String> problems) {
        if (network.fork(gate.piece()).isPresent()) {
            if (!gate.gate().equals(Fork.GATE)) {
                problems.add(road.name() + " runs to " + gate.gate() + " of " + gate.piece() + ", a fork");
            }
            return;
        }
        final Optional<Junction> junction = network.junction(gate.piece());
        if (junction.isEmpty()) {
            if (network.landmarks().stream().noneMatch(l -> l.name().equals(gate.piece()))) {
                problems.add(road.name() + " runs to " + gate.piece() + ", which is not there");
            }
        } else if (!junction.get().has(gate.gate())) {
            problems.add(road.name() + " runs to " + gate.gate() + " of " + gate.piece() + ", which has no such arm");
        }
    }

    private void junction(final Junction junction, final List<String> problems) {
        for (final Arm arm : junction.arms()) {
            met(junction.name() + "'s " + arm.name(), new End.Gate(junction.name(), arm.name()), problems);
            approach(junction, arm, problems);
        }
        if (junction.heights() instanceof Heights.Through through) {
            on(junction.name(), through.road(), through.at(), problems);
        }
        if (junction.heights() instanceof Heights.Level) {
            junction.arms().stream().filter(arm -> junction.next(arm, Side.RIGHT).left().stated().isPresent()
                            && arm.right().stated().isPresent()
                            && !arm.right().equals(junction.next(arm, Side.RIGHT).left()))
                    .forEach(arm -> problems.add(junction.name() + "'s corner to the right of " + arm.name()
                            + " is stated twice, and not alike"));
        }
        for (final Movement movement : junction.movements().or(List.of())) {
            place(junction, movement.from(), true, problems);
            place(junction, movement.to(), false, problems);
        }
        if (junction.rightOfWay().stated().orElse(null) instanceof RightOfWay.GiveWay give) {
            give.legs().stream().filter(leg -> !junction.legs().contains(leg))
                    .forEach(leg -> problems.add(junction.name() + " has no leg " + leg + " to give way"));
        }
    }

    /** Whether one road's end is at {@code gate}, and no more. */
    private void met(final String what, final End.Gate gate, final List<String> problems) {
        final long met = network.roads().stream().flatMap(r -> ends(r).stream()).filter(gate::equals).count();
        if (met != 1) {
            problems.add(what + " is run to by " + met + " roads' ends, not one");
        }
    }

    /** Whether a piece is on a road there is, and not past its end. */
    private void on(final String what, final String called, final double at, final List<String> problems) {
        final Optional<Road> road = network.road(called);
        if (road.isEmpty()) {
            problems.add(what + " is on " + called + ", which is no road");
        } else if (at > road.get().length().orElse(Double.POSITIVE_INFINITY) + 1e-6) {
            problems.add(what + " is past the end of " + called);
        }
    }

    /** An approach stated as a whole lays the strips its road has. */
    private void approach(final Junction junction, final Arm arm, final List<String> problems) {
        if (arm.approach().stated().orElse(null) instanceof Approach.Whole whole) {
            at(junction, arm.name()).map(Leg::road)
                    .filter(road -> whole.sections().stream().anyMatch(s -> s.laid().size() != road.strips().count()))
                    .ifPresent(road -> problems.add(junction.name() + "'s approach to " + arm.name()
                            + " lays other strips than " + road.name() + " has"));
        }
    }

    /** Whether {@code place} is a lane there, going into the junction or out of it as {@code in} says. */
    private void place(final Junction junction, final Movement.Place place, final boolean in,
                       final List<String> problems) {
        final boolean there = at(junction, place.leg()).filter(leg -> leg.road().strips().called(place.lane())
                .filter(s -> s instanceof Strip.Lane lane && (lane.way() == leg.in()) == in).isPresent()).isPresent();
        if (!there) {
            problems.add(junction.name() + " has no lane " + place.lane() + " going " + (in ? "in" : "out") + " by "
                    + place.leg());
        }
    }

    /** A leg of a junction: the road it is of, and which way along that road goes into the junction. */
    private record Leg(Road road, Strip.Way in) {
    }

    private Optional<Leg> at(final Junction junction, final String leg) {
        if (junction.heights() instanceof Heights.Through through && !junction.has(leg)) {
            return switch (leg) {
                case Junction.BACK -> network.road(through.road()).map(r -> new Leg(r, Strip.Way.WITH));
                case Junction.AHEAD -> network.road(through.road()).map(r -> new Leg(r, Strip.Way.AGAINST));
                default -> Optional.empty();
            };
        }
        final End.Gate gate = new End.Gate(junction.name(), leg);
        return network.at(junction.name(), leg)
                .map(r -> new Leg(r, gate.equals(r.finish()) ? Strip.Way.WITH : Strip.Way.AGAINST));
    }

    private List<End.Gate> ends(final Road road) {
        final List<End.Gate> gates = new ArrayList<>();
        for (final End end : List.of(road.start(), road.finish())) {
            if (end instanceof End.Gate gate) {
                gates.add(gate);
            }
        }
        return gates;
    }
}
