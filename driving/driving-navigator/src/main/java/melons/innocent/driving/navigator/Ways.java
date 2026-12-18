package melons.innocent.driving.navigator;

import melons.innocent.road.design.Area;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Passage;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Every way a car may go on a network's roads: along each road the way it runs, and on round again on one that goes
 * round; and from one road on to another, where the one leaves or joins the other at a fork, and through a junction by
 * each of its passages. Made once, and then only read.
 */
final class Ways {

    /** How fast a car goes through a junction, at most, in km/h. */
    private static final double THROUGH = 30;
    /** Centimetres a second in a km/h. */
    private static final double KMH = 100 / 3.6;

    /**
     * Where a car may go from one road on to another.
     *
     * @param from where it leaves the one
     * @param to   where it comes on to the other
     * @param time how long that takes, in seconds
     * @param at   the fork or junction it does that at, by name
     */
    record Change(Place from, Place to, double time, String at) {
    }

    private final Map<String, Double> lengths = new LinkedHashMap<>();
    private final Map<String, Double> speeds = new LinkedHashMap<>();
    private final Set<String> round = new HashSet<>();
    private final List<Change> changes = new ArrayList<>();

    /** The ways on {@code layout}'s roads, as they are laid out. */
    Ways(final Layout layout) {
        final Network network = layout.network();
        for (final Road road : network.roads()) {
            if (layout.lines().containsKey(road.name())) {
                lengths.put(road.name(), layout.lines().get(road.name()).road().length());
                speeds.put(road.name(), layout.standards().rules(road.asked(), network.over(road)).orElseThrow()
                        .motion().speed() * KMH);
                if (road.finish() instanceof End.Round) {
                    round.add(road.name());
                }
            }
        }
        network.forks().stream().filter(fork -> lengths.containsKey(fork.road())).forEach(fork -> forked(network,
                fork));
        network.junctions().forEach(junction -> passed(layout, junction));
    }

    /** How long each road is, in centimetres, by name. */
    Map<String, Double> lengths() {
        return Collections.unmodifiableMap(lengths);
    }

    /** How fast each road is driven, in centimetres a second, by name. */
    double speed(final String road) {
        return speeds.get(road);
    }

    /** Whether {@code road} goes round, on into itself. */
    boolean round(final String road) {
        return round.contains(road);
    }

    /** Every way from one road on to another. */
    List<Change> changes() {
        return Collections.unmodifiableList(changes);
    }

    /**
     * At {@code fork}: off its road on to whatever leaves there, on to it from whatever joins there; and from whatever
     * joins there straight on into whatever leaves.
     */
    private void forked(final Network network, final Fork fork) {
        final List<Road> joining = network.roads().stream().filter(road -> lengths.containsKey(road.name())
                && road.finish().equals(fork.gate())).toList();
        final List<Road> leaving = network.roads().stream().filter(road -> lengths.containsKey(road.name())
                && road.start().equals(fork.gate())).toList();
        final Place on = new Place(fork.road(), fork.at());
        for (final Road road : leaving) {
            changes.add(new Change(on, new Place(road.name(), 0), 0, fork.name()));
        }
        for (final Road road : joining) {
            final Place end = new Place(road.name(), lengths.get(road.name()));
            changes.add(new Change(end, on, 0, fork.name()));
            leaving.forEach(next -> changes.add(new Change(end, new Place(next.name(), 0), 0, fork.name())));
        }
    }

    /** Through {@code junction}: from each road that comes in to each it may go on to, the quickest way there. */
    private void passed(final Layout layout, final Junction junction) {
        final Map<List<String>, Double> quickest = new LinkedHashMap<>();
        for (final Passage passage : new Area(layout, junction).passages()) {
            final String in = passage.from().road();
            final String out = passage.to().road();
            if (lengths.containsKey(in) && lengths.containsKey(out)) {
                quickest.merge(List.of(in, out), passage.length() / (THROUGH * KMH), Math::min);
            }
        }
        quickest.forEach((roads, time) -> changes.add(new Change(new Place(roads.get(0), lengths.get(roads.get(0))),
                new Place(roads.get(1), 0), time, junction.name())));
    }
}
