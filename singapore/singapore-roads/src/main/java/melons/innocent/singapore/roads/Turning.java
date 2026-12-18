package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.mapping.Carriageways;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;

/**
 * Makes turns, which no map has, roads of a network's, each a slip road that comes exactly to where it goes.
 *
 * @param standards what they are built to
 */
record Turning(Standards standards) implements Scalar {

    /** {@code network} with {@code turns}. */
    Network with(final Network network, final List<Turn> turns) {
        Network all = network;
        for (final Turn turn : turns) {
            all = with(all, turn);
        }
        return all;
    }

    private Network with(final Network network, final Turn turn) {
        final double end = new Layout(network, standards).lines().get(turn.from()).road().length();
        final Fork off = new Fork(turn.name() + " off", turn.from(), end, turn.off());
        final Fork on = new Fork(turn.name() + " on", turn.onto(), turn.at(), turn.side());
        final Road begun = road(turn, off, on);
        final Network all = with(network, begun, List.of(off, on));
        final Layout layout = new Layout(all, standards);
        return with(network, new Lengths(turn, begun, standards.rules(begun.asked(), all.over(begun)).orElseThrow(),
                layout.lines().get(turn.name()).start(), layout.forked(on).orElseThrow().gate()).found(),
                List.of(off, on));
    }

    private Network with(final Network network, final Road road, final List<Fork> more) {
        final List<Road> roads = new ArrayList<>(network.roads());
        roads.add(road);
        final List<Fork> forks = new ArrayList<>(network.forks());
        forks.addAll(more);
        return new Network(network.governed(), roads, network.junctions(), forks, network.separations(),
                network.landmarks());
    }

    private Road road(final Turn turn, final Fork off, final Fork on) {
        final Carriageways carriageways = new Carriageways();
        return new Road(turn.name(), new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40), new Given.Derived<>(),
                new Given.Derived<>(), carriageways.strips(turn.lanes()), off.gate(), on.gate(), turn.parts().stream()
                .map(part -> new Section(part.length(), carriageways.laid(turn.lanes(), turn.lanes()))
                        .bending(bend(part.curvature()))).toList(), List.of(), List.of());
    }

    private Bend bend(final double curvature) {
        return curvature == 0 ? new Bend.Straight() : new Bend.Curve(1 / Math.abs(curvature), curvature > 0 ? Side.RIGHT
                : Side.LEFT);
    }
}
