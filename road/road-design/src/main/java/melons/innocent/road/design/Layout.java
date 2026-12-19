package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A whole network laid out over the map from what it says alone: each road from where it is placed, or from the fork it
 * leaves another at; and how far each road that joins another comes from where it should.
 *
 * @param network   it
 * @param standards what its roads are built to
 * @param lines     each road's line, by its name: of those that could be laid out
 */
public record Layout(Network network, Standards standards, Map<String, Alignment> lines) implements Scalar {

    /**
     * Which way of working roads out this is: one more, whenever the same road comes out another than it did. Roads
     * laid out by two versions are not to be looked for to agree.
     */
    public static final int VERSION = 1;

    /** A road that joins another, and how far its end is from the lanes it should run into.
     *
     * @param road  the road, by name
     * @param fork  where it joins
     * @param off   how far across the map, in centimetres
     * @param over  how much higher than they its end is
     * @param aside how far round from the way those lanes head its end heads, in degrees
     */
    public record Joined(String road, Fork fork, double off, double over, double aside) implements Scalar {
    }

    public Layout {
        lines = Collections.unmodifiableMap(new LinkedHashMap<>(lines));
    }

    /** {@code network}, which nothing is wrong with, laid out. */
    public Layout(final Network network, final Standards standards) {
        this(network, standards, new Laying(network, standards).lines());
    }

    /** {@code fork} worked out, if the two roads at it could be laid out. */
    public Optional<Forked> forked(final Fork fork) {
        return network.at(fork.name(), Fork.GATE).map(Road::name).map(lines::get).filter(line -> lines
                .containsKey(fork.road())).map(line -> new Forked(fork, lines.get(fork.road()), line.road()));
    }

    /** Every road that joins another, and how far out it comes. */
    public List<Joined> joined() {
        final List<Joined> joined = new ArrayList<>();
        for (final Fork fork : network.forks()) {
            forked(fork).filter(forked -> !forked.leaving()).ifPresent(forked -> {
                final Pose gate = forked.gate();
                final Pose end = lines.get(forked.branch().road().name()).end();
                joined.add(new Joined(forked.branch().road().name(), fork, StrictMath.hypot(end.x() - gate.x(),
                        end.z() - gate.z()), end.up() - gate.up(), Math.IEEEremainder(end.heading()
                                - gate.heading(), 360)));
            });
        }
        return joined;
    }

    /**
     * A road that finishes at a junction, and how far its end is from the mouth it should come to.
     *
     * @param road     the road, by name
     * @param junction the junction
     * @param off      how far across the map, in centimetres
     * @param over     how much higher its end is
     * @param aside    how far round from the way the mouth faces its end heads, in degrees
     */
    public record Arrived(String road, String junction, double off, double over, double aside) implements Scalar {
    }

    /** Every road that finishes at a junction, and how far out it comes. */
    public List<Arrived> arrived() {
        final List<Arrived> arrived = new ArrayList<>();
        for (final Junction junction : network.junctions()) {
            for (final Mouth mouth : junction.mouths()) {
                network.at(junction.name(), mouth.name()).filter(road -> junction.gate(mouth).equals(road.finish()))
                        .map(Road::name).map(lines::get).ifPresent(line -> {
                            final Pose there = junction.pose(mouth);
                            arrived.add(new Arrived(line.road().road().name(), junction.name(), StrictMath.hypot(line
                                    .end().x() - there.x(), line.end().z() - there.z()), line.end().up()
                                            - there.up(), Math.IEEEremainder(line.end().heading() - there.heading()
                                                    - 180, 360)));
                        });
            }
        }
        return arrived;
    }

    /** The laying of it, road after road. */
    private record Laying(Network network, Standards standards) {

        Map<String, Alignment> lines() {
            final Map<String, Alignment> lines = new LinkedHashMap<>();
            for (final String name : network.order().orElseThrow()) {
                network.road(name).filter(road -> road.length().isPresent()).ifPresent(road -> start(road,
                        worked(road), lines).ifPresent(start -> lines.put(name, new Alignment(worked(new Held(network,
                                standards, lines).graded(road, this::worked, start, finish(road, start, lines))),
                                start))));
            }
            return lines;
        }

        private Worked worked(final Road road) {
            return new Worked(road, standards.rules(road.asked(), network.over(road)).orElseThrow(),
                    network.forks().stream().filter(fork -> fork.road().equals(road.name())).map(Fork::at).toList());
        }

        /**
         * How high {@code road}'s far end is, where that is known before it is laid: the junction's, the road it
         * joins, where that is laid, or its own start, where it comes round to it.
         */
        private OptionalDouble finish(final Road road, final Pose start, final Map<String, Alignment> lines) {
            return switch (road.finish()) {
                case End.Placed(final Pose at) -> OptionalDouble.of(at.up());
                case End.Gate gate -> network.fork(gate.piece()).filter(fork -> lines.containsKey(fork.road()))
                        .map(fork -> OptionalDouble.of(lines.get(fork.road()).at(fork.at()).up())).orElseGet(() ->
                                network.junction(gate.piece()).map(junction -> OptionalDouble.of(junction.up()))
                                        .orElse(OptionalDouble.empty()));
                case End.Free free -> OptionalDouble.empty();
                case End.Round round -> OptionalDouble.of(start.up());
            };
        }

        private Optional<Pose> start(final Road road, final Worked worked, final Map<String, Alignment> lines) {
            return switch (road.start()) {
                case End.Placed(final Pose at) -> Optional.of(at);
                case End.Gate gate -> network.fork(gate.piece()).filter(fork -> lines.containsKey(fork.road()))
                        .map(fork -> new Forked(fork, lines.get(fork.road()), worked).gate())
                        .or(() -> network.junction(gate.piece()).flatMap(junction -> junction.mouth(gate.gate())
                                .map(junction::pose)));
                case End.Free free -> Optional.empty();
                case End.Round round -> Optional.empty();
            };
        }
    }
}
