package melons.innocent.driving.guidance;

import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/** A car as it goes along a lane, or a route, in the middle of it or aside of that. */
record Driven(MapWorks map) {

    private static final double APART = 500;

    /** Every few metres along a lane, so far to the right of its middle. */
    List<Fix> lane(final String section, final Way way, final double aside) {
        final List<Pose> path = map.works().get(section).path(way, APART);
        final List<Fix> lane = new ArrayList<>();
        for (int k = 0; k + 1 < path.size(); k++) {
            final Pose one = path.get(k);
            final Pose other = path.get(k + 1);
            final double yaw = Math.atan2(other.x() - one.x(), other.z() - one.z());
            lane.add(new Fix((one.x() + other.x()) / 2 + aside * Math.cos(yaw), (one.z() + other.z()) / 2 - aside * Math
                    .sin(yaw), (one.up() + other.up()) / 2, Math.toDegrees(yaw)));
        }
        return lane;
    }

    List<Fix> route(final Routes.Route route) {
        final List<Fix> driven = new ArrayList<>();
        for (final Routes.Leg leg : route.legs()) {
            final Works works = map.works().get(leg.section());
            driven.addAll(lane(leg.section(), works.ways().stream().filter(way -> way.comes().equals(leg.comes()) && way
                    .goes().equals(leg.goes())).findFirst().orElseThrow(), 0));
        }
        return driven;
    }

    /** Half way along a section, come into by the first of its ends. */
    Routes.Place middle(final String section) {
        final Way way = map.works().get(section).ways().getFirst();
        return new Routes.Place(section, way.comes(), map.works().get(section).length(way.comes(), way.goes()) / 2);
    }
}
