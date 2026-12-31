package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import melons.innocent.driving.guidance.Spot;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;

/**
 * How a way goes on from wherever a motorcycle has been ridden to: straight on along it, if it is on it; or else back
 * to it by the shortest way there is, to the first section still to come that can be come to.
 */
final class Onward {

    /** A way on, and the step of the way there was that it has come as far as, or is next after. */
    record On(MapWorks.Course course, int gone) {
    }

    private final MapWorks map;
    private final MapWorks.Course way;
    private final Routes routes;

    Onward(final MapWorks map, final MapWorks.Course way) {
        this.map = map;
        this.way = way;
        this.routes = new Routes(map);
    }

    /**
     * How far on along the way {@code spot} is, that had come as far as its {@code gone}th step and has gone
     * {@code far} centimetres since: no less than that, and no further than it can have come. A way may go over a
     * section again, long after.
     */
    int come(final Spot spot, final int gone, final double far) {
        double between = 0;
        for (int k = gone; k < way.steps().size() && between <= far; k++) {
            final MapWorks.Course.Step step = way.steps().get(k);
            if (same(step, spot)) {
                return k;
            }
            between += k == gone ? 0 : map.works().get(step.section()).length(step.comes(), step.goes());
        }
        return gone;
    }

    /** The way on from {@code spot}, come as far as that; nothing, where there is none. */
    Optional<On> from(final Spot spot, final int gone) {
        final List<MapWorks.Course.Step> steps = way.steps();
        if (same(steps.get(gone), spot)) {
            return Optional.of(new On(new MapWorks.Course(steps.subList(gone, steps.size())), gone));
        }
        final Routes.Place here = new Routes.Place(spot.section(), spot.way().comes(), Optional.of(spot.way().goes()),
                spot.along());
        for (int k = gone + 1; k < steps.size(); k++) {
            final Optional<Routes.Route> back = routes.route(here, new Routes.Place(steps.get(k).section(), steps.get(k)
                    .comes(), 0));
            if (back.isPresent()) {
                final List<MapWorks.Course.Step> on = new ArrayList<>();
                final List<Routes.Leg> legs = back.get().legs();
                legs.subList(0, legs.size() - 1).forEach(leg -> on.add(new MapWorks.Course.Step(leg.section(), leg
                        .comes(), leg.goes())));
                on.addAll(steps.subList(k, steps.size()));
                return Optional.of(new On(new MapWorks.Course(on), k - 1));
            }
        }
        return Optional.empty();
    }

    private boolean same(final MapWorks.Course.Step step, final Spot spot) {
        return step.section().equals(spot.section()) && step.comes().equals(spot.way().comes()) && step.goes().equals(
                spot.way().goes());
    }
}
