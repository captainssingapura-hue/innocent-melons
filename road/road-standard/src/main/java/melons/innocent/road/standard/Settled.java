package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Approach;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;


/**
 * A whole network settled by its standards: each road by its own rules ({@link Settling}); each corner of a junction
 * as far round as the longest vehicle allowed on all the roads of both arms it is between; each approach its road's
 * landing and speed; and each fork its road's nose.
 *
 * @param standards what there is to build to
 */
public record Settled(Standards standards) implements StatelessFunctionalObject {

    /** {@code network}, which nothing is wrong with, settled. */
    public Network network(final Network network) {
        return new Network(network.governed(), network.roads().stream()
                .map(road -> new Settling(rules(network, road)).settled(road)).toList(),
                network.junctions().stream().map(junction -> junction(network, junction)).toList(),
                network.forks().stream().map(fork -> new Fork(fork.name(), fork.road(), fork.at(), fork.side(),
                        new Given.Stated<>(fork.nose().or(rules(network, network.road(fork.road()).orElseThrow())
                                .room().nose())))).toList(), network.separations(), network.landmarks());
    }

    private Junction junction(final Network network, final Junction junction) {
        return junction.with(junction.arms().stream().map(arm -> new Arm(arm.name(), arm.mouths().stream()
                .map(mouth -> mouth(network, junction, mouth)).toList(), new Given.Stated<>(arm.corner().or(Math.min(
                        corner(network, junction, arm), corner(network, junction, junction.next(arm))))))).toList());
    }

    private Mouth mouth(final Network network, final Junction junction, final Mouth mouth) {
        final Rules rules = rules(network, network.at(junction.name(), mouth.name()).orElseThrow());
        final Approach approach = mouth.approach().stated().orElse(new Approach.Eased(new Given.Derived<>(),
                new Given.Derived<>()));
        return new Mouth(mouth.name(), mouth.x(), mouth.z(), mouth.facing(), new Given.Stated<>(switch (approach) {
            case Approach.Eased eased -> new Approach.Eased(
                    new Given.Stated<>(eased.landing().or(rules.room().landing())),
                    new Given.Stated<>(eased.speed().or(rules.motion().speed())));
            case Approach.Whole whole -> whole;
        }));
    }

    /** How far round the longest vehicle allowed on all the roads of {@code arm} turns. */
    private double corner(final Network network, final Junction junction, final Arm arm) {
        return arm.mouths().stream().mapToDouble(mouth -> rules(network, network.at(junction.name(), mouth.name())
                .orElseThrow()).room().corner()).min().orElseThrow();
    }

    private Rules rules(final Network network, final Road road) {
        return standards.rules(road.asked(), network.over(road)).orElseThrow();
    }
}
