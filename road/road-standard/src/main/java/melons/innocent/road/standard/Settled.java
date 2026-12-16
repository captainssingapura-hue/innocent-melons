package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Approach;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Heights;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Side;

import java.util.Optional;

/**
 * A whole network settled by its standards: each road by its own rules ({@link Settling}); each corner of a junction
 * as far round as the longest vehicle allowed on both the roads it is between; each approach its road's landing and
 * speed; and each fork its road's nose.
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
        return new Junction(junction.name(), junction.heights(), junction.arms().stream()
                .map(arm -> arm(network, junction, arm)).toList(), junction.movements(), junction.rightOfWay());
    }

    private Arm arm(final Network network, final Junction junction, final Arm arm) {
        final Rules rules = rules(network, road(network, junction, arm));
        final Approach approach = arm.approach().stated().orElse(new Approach.Eased(new Given.Derived<>(),
                new Given.Derived<>()));
        return new Arm(arm.name(), arm.bearing(), corner(network, junction, arm, Side.LEFT),
                corner(network, junction, arm, Side.RIGHT), new Given.Stated<>(switch (approach) {
                    case Approach.Eased eased -> new Approach.Eased(
                            new Given.Stated<>(eased.landing().or(rules.room().landing())),
                            new Given.Stated<>(eased.speed().or(rules.motion().speed())));
                    case Approach.Whole whole -> whole;
                }));
    }

    /** A corner, as it is stated by either arm it is between; or as both their roads allow. */
    private Given<Double> corner(final Network network, final Junction junction, final Arm arm, final Side side) {
        final Optional<Double> own = (side == Side.LEFT ? arm.left() : arm.right()).stated();
        final double here = rules(network, road(network, junction, arm)).room().corner();
        return new Given.Stated<>(own.orElseGet(() -> switch (junction.heights()) {
            case Heights.Through through -> Math.min(here, rules(network, network.road(through.road()).orElseThrow())
                    .room().corner());
            case Heights.Level level -> {
                final Arm next = junction.next(arm, side);
                yield (side == Side.LEFT ? next.right() : next.left()).or(Math.min(here,
                        rules(network, road(network, junction, next)).room().corner()));
            }
        }));
    }

    private Road road(final Network network, final Junction junction, final Arm arm) {
        return network.at(junction.name(), arm.name()).orElseThrow();
    }

    private Rules rules(final Network network, final Road road) {
        return standards.rules(road.asked(), network.over(road)).orElseThrow();
    }
}
