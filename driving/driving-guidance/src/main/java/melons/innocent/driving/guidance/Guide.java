package melons.innocent.driving.guidance;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;

import java.util.List;
import java.util.Optional;

/**
 * Leads a car to where it is to go: how far it has come along its route, what to do next and how far ahead that is, and
 * how far there is still to go. Where the car leaves the route, a new one from where it is; once it is there, nothing
 * more to do. To be used on one thread.
 */
public final class Guide {

    /** How near where it is going a car is there, in centimetres. */
    private static final double THERE = 1_500;
    /** How many times running a car is found off its route before it is found a new one. */
    private static final int LOST = 30;

    /**
     * What a driver is told. In centimetres.
     *
     * @param next  what to do next
     * @param ahead how far ahead that is
     * @param left  how far there is still to go
     */
    public record Told(String next, double ahead, double left) implements Scalar {
    }

    private final Finder finder;
    private final Routes routes;
    private final Directions directions;
    private Optional<Routes.Place> to = Optional.empty();
    private Optional<Routes.Route> route = Optional.empty();
    private List<Direction> said = List.of();
    private int leg;
    private int lost;
    private double come;
    private boolean there;

    /** Over any map of roads. */
    public Guide(final MapWorks map) {
        this.finder = new Finder(map);
        this.routes = new Routes(map);
        this.directions = new Directions(map);
    }

    /** It is to lead to {@code place}, from wherever the car is next found. */
    public void to(final Routes.Place place) {
        to = Optional.of(place);
        route = Optional.empty();
        there = false;
    }

    /** It is to lead nowhere. */
    public void cleared() {
        to = Optional.empty();
        route = Optional.empty();
        said = List.of();
    }

    /** How far along the route the car has come, in centimetres. */
    public double come() {
        return come;
    }

    /** The way it leads, if it has found one. */
    public Optional<Routes.Route> route() {
        return route;
    }

    /** What to do along that, in order. */
    public List<Direction> directions() {
        return said;
    }

    /** Where a car is; nothing, off the roads. */
    public Optional<Spot> spot(final Fix car) {
        return finder.spot(car);
    }

    /** The lane at a place on the map, seen from above, if one is no further off than {@code within}. */
    public Optional<Spot> picked(final double x, final double z, final double within) {
        return finder.picked(x, z, within);
    }

    /** What to tell a driver whose car is at {@code car}: nothing, if it leads nowhere. */
    public Optional<Told> along(final Fix car) {
        if (to.isEmpty()) {
            return Optional.empty();
        }
        final List<Spot> here = finder.spots(car).stream().filter(Spot::with).toList();
        if (!here.isEmpty() && (route.isEmpty() || !there && !followed(here) && ++lost > LOST)) {
            routed(here.getFirst());
        }
        if (route.isEmpty()) {
            return Optional.of(new Told(here.isEmpty() ? "Finding the way" : "No way there from here", 0, 0));
        }
        final Routes.Route way = route.get();
        there = there || leg == way.legs().size() - 1 && come >= way.length() - THERE;
        if (there) {
            return Optional.of(new Told("You are there", 0, 0));
        }
        final Direction next = said.stream().filter(direction -> direction.at() > come).findFirst().orElse(said
                .getLast());
        return Optional.of(new Told(next.says(), next.at() - come, way.length() - come));
    }

    /** A new way from {@code here}, if there is one. */
    private void routed(final Spot here) {
        // past half of it, which way one goes through it is settled
        final Optional<String> goes = here.along() > here.length() / 2 ? Optional.of(here.way().goes())
                : Optional.empty();
        route = routes.route(new Routes.Place(here.section(), here.way().comes(), goes, here.along()), to
                .orElseThrow());
        said = route.map(directions::of).orElse(List.of());
        leg = 0;
        lost = 0;
        come = 0;
    }

    private boolean on(final Spot spot, final Routes.Leg one) {
        return spot.section().equals(one.section()) && spot.way().comes().equals(one.comes()) && spot.way().goes()
                .equals(one.goes());
    }

    /** Whether any place the car may be is on the route, from the leg it was on: if one is, how far it has come. */
    private boolean followed(final List<Spot> here) {
        final List<Routes.Leg> legs = route.orElseThrow().legs();
        double before = 0;
        for (int j = 0; j < legs.size(); j++) {
            final Routes.Leg one = legs.get(j);
            if (j >= leg) {
                final Optional<Spot> on = here.stream().filter(spot -> on(spot, one)).findFirst();
                if (on.isPresent()) {
                    leg = j;
                    lost = 0;
                    come = before + Math.clamp(on.get().along() - one.from(), 0, one.length());
                    return true;
                }
            }
            before += one.length();
        }
        return false;
    }
}
