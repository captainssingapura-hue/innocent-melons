package melons.innocent.driving.navigator;

import melons.innocent.road.design.Layout;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.TreeSet;

/**
 * Finds the quickest way from one place on the roads to another, as they let a car go: along each road the way it
 * runs, and from one on to another where they meet.
 *
 * <p>Made once for a network, as long as the junctions take to be worked through, and then only read.
 */
public final class Router {

    private final Ways ways;

    /** For the roads of {@code layout}, as they are laid out. */
    public Router(final Layout layout) {
        this.ways = new Ways(layout);
    }

    /**
     * A way from one place to another, a step: along a road, or on to another.
     *
     * @param to   where it goes
     * @param time how long it takes, in seconds
     * @param at   where it goes on to another road, by name; nothing, along one
     */
    private record Step(Place to, double time, String at) {
    }

    /** How a place was reached first: from where, by which step, and how long after setting out. */
    private record Reached(Place place, double time, Place from, Step step) {
    }

    /** The quickest way from {@code from} to {@code to}; none, if there is no way there. */
    public Optional<Route> route(final Place from, final Place to) {
        final Map<Place, List<Step>> steps = steps(from, to);
        final Map<Place, Reached> reached = new HashMap<>();
        final PriorityQueue<Reached> next = new PriorityQueue<>(Comparator.comparingDouble(Reached::time));
        next.add(new Reached(from, 0, from, new Step(from, 0, "")));
        while (!next.isEmpty()) {
            final Reached one = next.poll();
            if (reached.putIfAbsent(one.place(), one) != null) {
                continue;
            }
            if (one.place().equals(to)) {
                return Optional.of(route(reached, to));
            }
            for (final Step step : steps.getOrDefault(one.place(), List.of())) {
                if (!reached.containsKey(step.to())) {
                    next.add(new Reached(step.to(), one.time() + step.time(), one.place(), step));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Each step from each place where a car may stop or go on to another road: along each road from each such place
     * to the next, round from its end to its start on one that goes round, and from one road on to another.
     */
    private Map<Place, List<Step>> steps(final Place from, final Place to) {
        final Map<String, TreeSet<Double>> stops = new HashMap<>();
        ways.lengths().forEach((road, length) -> stops.put(road, new TreeSet<>(List.of(0.0, length))));
        for (final Ways.Change change : ways.changes()) {
            stops.get(change.from().road()).add(change.from().along());
            stops.get(change.to().road()).add(change.to().along());
        }
        stops.get(from.road()).add(from.along());
        stops.get(to.road()).add(to.along());
        final Map<Place, List<Step>> steps = new HashMap<>();
        stops.forEach((road, along) -> {
            Double before = null;
            for (final double at : along) {
                if (before != null) {
                    step(steps, new Place(road, before), new Step(new Place(road, at), (at - before) / ways
                            .speed(road), ""));
                }
                before = at;
            }
            if (ways.round(road)) {
                step(steps, new Place(road, along.last()), new Step(new Place(road, 0), 0, ""));
            }
        });
        ways.changes().forEach(change -> step(steps, change.from(), new Step(change.to(), change.time(),
                change.at())));
        return steps;
    }

    private void step(final Map<Place, List<Step>> steps, final Place from, final Step step) {
        steps.computeIfAbsent(from, place -> new ArrayList<>()).add(step);
    }

    /** The way to {@code to}, back from it to where it set out, legs whole: round a road and on, as one. */
    private Route route(final Map<Place, Reached> reached, final Place to) {
        final List<Reached> back = new ArrayList<>();
        Reached at = reached.get(to);
        while (!at.from().equals(at.place())) {
            back.add(at);
            at = reached.get(at.from());
        }
        final List<Leg> legs = new ArrayList<>();
        final List<String> via = new ArrayList<>();
        Leg leg = new Leg(at.place().road(), at.place().along(), at.place().along());
        for (final Reached one : back.reversed()) {
            if (!one.step().at().isEmpty()) {
                legs.add(leg);
                via.add(one.step().at());
                leg = new Leg(one.place().road(), one.place().along(), one.place().along());
            } else if (one.place().along() < one.from().along()) {
                // round, past where it begins
                leg = new Leg(leg.road(), leg.from(), leg.to() + ways.lengths().get(leg.road()) - one.from().along());
            } else {
                leg = new Leg(leg.road(), leg.from(), leg.to() + one.place().along() - one.from().along());
            }
        }
        legs.add(leg);
        return new Route(legs, via, legs.stream().mapToDouble(Leg::length).sum(), reached.get(to).time());
    }
}
