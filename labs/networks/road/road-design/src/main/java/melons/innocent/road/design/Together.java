package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Where roads are one, as they are meant to be: at each end of a road that is at a fork, the road it is on there; and
 * if that is all but at an end of its own, which is at a fork too, the road that is on, and so on.
 *
 * @param ends each such end, by its road
 */
record Together(Map<String, List<At>> ends) implements Scalar {

    /** How near a fork two roads that run together there begin to; and how far apart two leave a road as one. */
    private static final double NEAR = 4_000;
    private static final double SAME = 20_000;
    /** How far from there two that do may still be together. */
    private static final double PARTING = 30_000;

    /**
     * An end of a road at another.
     *
     * @param end   how far along the road itself it is
     * @param road  the other road
     * @param along how far along that
     */
    record At(double end, String road, double along) implements Scalar {
    }

    Together(final Layout layout) {
        this(new HashMap<>());
        for (final Road road : layout.network().roads()) {
            final Alignment line = layout.lines().get(road.name());
            if (line != null) {
                final List<At> all = new ArrayList<>();
                on(layout, road, true, 0, all);
                on(layout, road, false, line.road().length(), all);
                ends.put(road.name(), all);
            }
        }
    }

    /** The road that the start of {@code road}, or its far end, is on, and what that is on if it is at its own. */
    private void on(final Layout layout, final Road road, final boolean start, final double end, final List<At> all) {
        final Network network = layout.network();
        Road from = road;
        double off = 0;
        while ((start ? from.start() : from.finish()) instanceof End.Gate gate && off < NEAR
                && all.size() < network.roads().size()) {
            final Fork fork = network.fork(gate.piece()).orElse(null);
            if (fork == null || !layout.lines().containsKey(fork.road())) {
                return;
            }
            all.add(new At(end, fork.road(), fork.at()));
            from = network.road(fork.road()).orElseThrow();
            off += start ? fork.at() : layout.lines().get(fork.road()).road().length() - fork.at();
        }
    }

    /** Whether the one road of {@code meeting} is on the other there, leaving it or joining it. */
    boolean on(final Meeting meeting) {
        return one(meeting).anyMatch(at -> at.road().equals(meeting.other()) && near(meeting.otherFrom(),
                meeting.otherTo(), at.along())) || other(meeting).anyMatch(at -> at.road().equals(meeting.road())
                && near(meeting.from(), meeting.to(), at.along()));
    }

    /**
     * What of {@code meeting} is not where the two leave a third road, or join it, at much the same place: there they
     * are one as its lanes are, and have so far to part in; all of it, if they do neither.
     */
    Optional<Meeting> but(final Meeting meeting) {
        final List<double[]> ends = one(meeting).flatMap(at -> other(meeting).filter(beside -> beside.road()
                .equals(at.road()) && Math.abs(beside.along() - at.along()) < SAME).map(beside -> new double[] {
                    at.end(), beside.end()})).toList();
        return meeting.where(spot -> ends.stream().noneMatch(end -> Math.abs(spot.s() - end[0]) < PARTING
                && Math.abs(spot.t() - end[1]) < PARTING));
    }

    private Stream<At> one(final Meeting meeting) {
        return ends.getOrDefault(meeting.road(), List.of()).stream().filter(at -> near(meeting.from(), meeting.to(),
                at.end()));
    }

    private Stream<At> other(final Meeting meeting) {
        return ends.getOrDefault(meeting.other(), List.of()).stream().filter(at -> near(meeting.otherFrom(),
                meeting.otherTo(), at.end()));
    }

    private boolean near(final double from, final double to, final double place) {
        return place > from - NEAR && place < to + NEAR;
    }
}
