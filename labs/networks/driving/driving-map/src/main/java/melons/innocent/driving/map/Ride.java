package melons.innocent.driving.map;

import melons.innocent.driving.guidance.Along;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;

import java.util.List;
import java.util.Optional;

/**
 * A car that goes by itself to wherever it is told, as fast all the way, and stands there: for a map to be tried with
 * nothing to drive on it. To be used on one thread.
 */
final class Ride {

    private static final double BILLION = 1e9;
    /** Over how far it goes over into the lane it is to be in, in centimetres. */
    private static final double OVER = 8_000;

    private final Routes routes;
    private final Along along;
    private final double speed;
    private Routes.Place at;
    private Optional<Routes.Route> route = Optional.empty();
    private List<Along.Place> places;
    private double gone;
    private long last;
    /** How far it was from the line of its way when it set out on it, and is less and less: it goes over to that. */
    private Fix was = new Fix(0, 0, 0, 0);

    /** One standing at {@code at}, that goes so many centimetres a second. */
    Ride(final MapWorks map, final Routes.Place at, final double speed) {
        this.routes = new Routes(map);
        this.along = new Along(map);
        this.speed = speed;
        this.at = at;
        this.places = along.places(routes.route(at, new Routes.Place(at.section(), at.comes(), at.goes(), at.along()
                + speed)).orElseThrow());
    }

    /** It is to go to {@code to}, if there is a way; or, told nowhere, to stand where it is. */
    void to(final Optional<Routes.Place> to) {
        final Fix from = fix(last);
        at = here();
        gone = 0;
        route = to.flatMap(place -> routes.route(at, place));
        route.ifPresent(way -> places = along.places(way));
        if (route.isEmpty()) {
            // it stands where it is, with nowhere to go on to
            places = List.of(new Along.Place(from.x(), from.z(), from.up(), 0), new Along.Place(from.x() + Math.sin(Math
                    .toRadians(from.yaw())), from.z() + Math.cos(Math.toRadians(from.yaw())), from.up(), 1));
        }
        was = new Fix(0, 0, 0, 0);
        final Fix set = fix(last);
        was = new Fix(from.x() - set.x(), from.z() - set.z(), 0, 0);
    }

    /** Where it has come to on its route, or stands. */
    private Routes.Place here() {
        if (route.isEmpty()) {
            return at;
        }
        double before = 0;
        for (final Routes.Leg leg : route.get().legs()) {
            if (gone <= before + leg.length()) {
                return new Routes.Place(leg.section(), leg.comes(), Optional.of(leg.goes()), leg.from() + gone
                        - before);
            }
            before += leg.length();
        }
        final Routes.Leg end = route.get().legs().getLast();
        return new Routes.Place(end.section(), end.comes(), Optional.of(end.goes()), end.to());
    }

    /** Where it is at {@code now}, in billionths of a second. */
    Fix fix(final long now) {
        if (route.isPresent() && last > 0) {
            gone = Math.min(route.get().length(), gone + speed * (now - last) / BILLION);
        }
        last = now;
        int next = 1;
        while (next < places.size() - 1 && places.get(next).gone() < gone) {
            next++;
        }
        final Along.Place one = places.get(next - 1);
        final Along.Place other = places.get(next);
        final double long1 = other.gone() - one.gone();
        final double on = long1 > 0 ? Math.clamp((gone - one.gone()) / long1, 0, 1) : 0;
        final double off = Math.max(0, 1 - gone / OVER);
        final double yaw = Math.toDegrees(Math.atan2(other.x() - one.x(), other.z() - one.z()));
        return new Fix(one.x() + on * (other.x() - one.x()) + off * was.x(), one.z() + on * (other.z() - one.z()) + off
                * was.z(), one.up() + on * (other.up() - one.up()), yaw);
    }
}
