package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Area;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A way round, to be driven for ever: roads one after another, each going on into the next and the last into the first,
 * through a junction by one of its ways through, or where one road leaves or joins another, or going round by itself.
 *
 * @param name  what it is called
 * @param roads them, in order
 */
record Loop(String name, List<String> roads) implements Scalar {

    Loop {
        roads = List.copyOf(roads);
    }

    /** Whatever keeps it from going round on {@code layout}, each said; nothing, if it does. */
    List<String> breaks(final Layout layout) {
        final Network network = layout.network();
        final List<String> breaks = new ArrayList<>();
        for (int k = 0; k < roads.size(); k++) {
            final Optional<Road> one = network.road(roads.get(k));
            final Optional<Road> next = network.road(roads.get((k + 1) % roads.size()));
            if (one.isEmpty() || next.isEmpty()) {
                breaks.add(name + ": there is no " + (one.isEmpty() ? roads.get(k) : roads.get((k + 1) % roads
                        .size())));
            } else if (!on(layout, one.get(), next.get())) {
                breaks.add(name + ": " + one.get().name() + " does not go on into " + next.get().name());
            }
        }
        return breaks;
    }

    /** Whether {@code one} goes on into {@code next}. */
    private boolean on(final Layout layout, final Road one, final Road next) {
        final Network network = layout.network();
        // a road that goes round goes on into itself, or into what leaves it
        if (one.finish() instanceof End.Round) {
            return one.equals(next) || joins(network, next.start(), one);
        }
        if (one.finish() instanceof End.Gate(final String piece, final String in)
                && next.start() instanceof End.Gate(final String same, final String out) && piece.equals(same)) {
            return network.junction(piece).map(junction -> new Area(layout, junction).passages().stream()
                    .anyMatch(passage -> passage.from().mouth().equals(in) && passage.to().mouth().equals(out)))
                    .orElse(in.equals(Fork.GATE) && out.equals(Fork.GATE));
        }
        // the one joins the next, or the next leaves the one
        return joins(network, one.finish(), next) || joins(network, next.start(), one);
    }

    /** Whether {@code end} is at a fork on {@code road}. */
    private boolean joins(final Network network, final End end, final Road road) {
        return end instanceof End.Gate(final String piece, final String gate) && network.fork(piece).map(Fork::road)
                .filter(road.name()::equals).isPresent();
    }

    /** How long it is, once round, in metres: of a road it is on only from where it joins it to where it leaves. */
    double length(final Layout layout) {
        final Network network = layout.network();
        double length = 0;
        for (int k = 0; k < roads.size(); k++) {
            final String road = roads.get(k);
            final End joins = network.road(roads.get((k + roads.size() - 1) % roads.size())).orElseThrow().finish();
            final End leaves = network.road(roads.get((k + 1) % roads.size())).orElseThrow().start();
            final double whole = layout.lines().get(road).road().length();
            final double along = at(network, road, leaves).orElse(whole) - at(network, road, joins).orElse(0);
            // on a road that goes round, past where it begins and on to where it is left
            length += along < 0 ? along + whole : along;
        }
        return length / 100;
    }

    /** How far along {@code road} the fork is that {@code end} is at, if it is at one on it. */
    private OptionalDouble at(final Network network, final String road, final End end) {
        return network.forks().stream().filter(fork -> fork.road().equals(road) && fork.gate().equals(end))
                .mapToDouble(Fork::at).findFirst();
    }
}
