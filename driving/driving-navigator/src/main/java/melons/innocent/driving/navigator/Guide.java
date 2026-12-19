package melons.innocent.driving.navigator;

import melons.innocent.road.design.Layout;

import java.util.List;
import java.util.Optional;

/**
 * Leads a car along a route to where it is to go: how far it has come along it, what to do next and how far ahead
 * that is, and how far and how long there is still to go. Where the car leaves the route, a new one from where it is;
 * once it is there, nothing more to do. To be used on one thread.
 */
final class Guide {

    /** How far before a leg begins or past where it ends along its road a car is still on it, in centimetres. */
    private static final double SLACK = 1_000;
    /** How near where it is going a car is there. */
    private static final double THERE = 1_500;
    /** How many times running a car is found off its route before it is found a new one. */
    private static final int LOST = 30;

    /**
     * What a driver is told.
     *
     * @param next  what to do next
     * @param ahead how far ahead that is, in centimetres
     * @param left  how far there is still to go
     * @param time  how long that takes, in seconds
     */
    record Told(String next, double ahead, double left, double time) {
    }

    private final Layout layout;
    private final Router router;
    private final Directions directions;
    private Optional<Place> to = Optional.empty();
    private Optional<Route> route = Optional.empty();
    private List<Direction> said = List.of();
    private int leg;
    private int lost;
    private double come;
    private boolean there;
    private int lane;

    Guide(final Layout layout) {
        this.layout = layout;
        this.router = new Router(layout);
        this.directions = new Directions(layout);
    }

    /** It is to lead to {@code place}, from wherever the car is next found. */
    void to(final Place place) {
        to = Optional.of(place);
        route = Optional.empty();
        there = false;
    }

    /** It is to lead nowhere. */
    void cleared() {
        to = Optional.empty();
        route = Optional.empty();
    }

    /** Where it leads, if anywhere. */
    Optional<Place> destination() {
        return to;
    }

    /** The way it leads, if it has found one. */
    Optional<Route> route() {
        return route;
    }

    /** Which lane the car was in where the route sets out, the first the rightmost; 0, in none. */
    int lane() {
        return lane;
    }

    /** How far along the route the car has come, in centimetres. */
    double come() {
        return come;
    }

    /** What to tell a driver whose car is at {@code car}: nothing, if it leads nowhere. */
    Optional<Told> along(final Optional<Spot> car) {
        if (to.isEmpty()) {
            return Optional.empty();
        }
        final Optional<Place> here = car.filter(spot -> layout.lines().containsKey(spot.road())).map(spot -> new Place(
                spot.road(), spot.along()));
        final Optional<Route> was = route;
        if (route.isEmpty()) {
            here.ifPresent(this::routed);
        } else if (here.isPresent() && !there && !followed(here.get()) && ++lost > LOST) {
            routed(here.get());
        }
        if (!route.equals(was)) {
            lane = car.map(Spot::lane).orElse(0);
        }
        if (route.isEmpty()) {
            return Optional.of(new Told(here.isPresent() ? "No way there from here" : "Finding the way", 0, 0, 0));
        }
        final Route way = route.get();
        there = there || leg == way.legs().size() - 1 && come >= way.length() - THERE;
        if (there) {
            return Optional.of(new Told("You are there", 0, 0, 0));
        }
        final Direction next = said.stream().filter(direction -> direction.at() > come).findFirst().orElse(said
                .getLast());
        final double left = way.length() - come;
        return Optional.of(new Told(next.says(), next.at() - come, left, way.time() * left / way.length()));
    }

    /** A new way from {@code here}, if there is one. */
    private void routed(final Place here) {
        route = router.route(here, to.orElseThrow());
        said = route.map(directions::of).orElse(List.of());
        leg = 0;
        lost = 0;
        come = 0;
    }

    /** Whether {@code here} is on the route, from the leg the car was on: if it is, how far it has come. */
    private boolean followed(final Place here) {
        final List<Leg> legs = route.orElseThrow().legs();
        double before = 0;
        for (int j = 0; j < legs.size(); j++) {
            final Leg one = legs.get(j);
            if (j >= leg && one.road().equals(here.road())) {
                double along = here.along();
                if (along < one.from() - SLACK && one.to() > layout.lines().get(one.road()).road().length()) {
                    // round, past where the road begins
                    along += layout.lines().get(one.road()).road().length();
                }
                if (along >= one.from() - SLACK && along <= one.to() + SLACK) {
                    leg = j;
                    lost = 0;
                    come = before + Math.clamp(along - one.from(), 0, one.length());
                    return true;
                }
            }
            before += one.length();
        }
        return false;
    }
}
