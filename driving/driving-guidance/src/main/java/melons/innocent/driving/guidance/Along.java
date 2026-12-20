package melons.innocent.driving.guidance;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The line a route goes over the ground: along the middles of lanes, in each section by the lane that goes on into the
 * one that is wanted next, or the nearest to that; so where it is to leave a road it is in the lane for that before.
 *
 * @param map the roads
 */
public record Along(MapWorks map) implements Scalar {

    /** How far apart the places it is told through are, in centimetres. */
    private static final double APART = 500;

    /** A place on it: how far east, how far north, how high, and how far along the route. In centimetres. */
    public record Place(double x, double z, double up, double gone) implements Scalar {
    }

    /** The places {@code route} goes through, one after another. */
    public List<Place> places(final Routes.Route route) {
        final List<Place> places = new ArrayList<>();
        final List<Way> ways = ways(route);
        double before = 0;
        for (int j = 0; j < ways.size(); j++) {
            final Routes.Leg leg = route.legs().get(j);
            final Works works = map.works().get(leg.section());
            final List<Pose> path = works.path(ways.get(j), APART);
            final double each = works.length(leg.comes(), leg.goes()) / (path.size() - 1);
            for (int k = 0; k < path.size(); k++) {
                final double on = k * each;
                // where a leg goes on from another both have the place, and it is told once
                if (on >= leg.from() && on <= leg.to() + each && (k > 0 || places.isEmpty())) {
                    places.add(new Place(path.get(k).x(), path.get(k).z(), path.get(k).up(), before + on - leg.from()));
                }
            }
            before += leg.length();
        }
        return List.copyOf(places);
    }

    /** By which lanes each leg is gone, told from the last back to the first: each as the next one wants it. */
    private List<Way> ways(final Routes.Route route) {
        final List<Way> ways = new ArrayList<>();
        int lane = 1;
        for (final Routes.Leg leg : route.legs().reversed()) {
            final int wanted = lane;
            final Way way = map.works().get(leg.section()).ways().stream().filter(one -> one.comes().equals(leg.comes())
                    && one.goes().equals(leg.goes())).min(Comparator.comparingInt(one -> Math.abs(one.out() - wanted)))
                    .orElseThrow();
            lane = way.in();
            ways.add(way);
        }
        return ways.reversed();
    }
}
