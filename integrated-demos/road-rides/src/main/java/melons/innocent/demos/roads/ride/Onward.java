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

    private final MapWorks.Course way;
    private final Routes routes;

    Onward(final MapWorks map, final MapWorks.Course way) {
        this.way = way;
        this.routes = new Routes(map);
    }

    /** How far on along the way {@code spot} is, that has come as far as its {@code gone}th step: no less than that. */
    int come(final Spot spot, final int gone) {
        for (int k = gone; k < way.steps().size(); k++) {
            if (same(way.steps().get(k), spot)) {
                return k;
            }
        }
        return gone;
    }

    /** The way on from {@code spot}, come as far as that; nothing, where there is none. */
    Optional<MapWorks.Course> from(final Spot spot, final int gone) {
        final List<MapWorks.Course.Step> steps = way.steps();
        if (same(steps.get(gone), spot)) {
            return Optional.of(new MapWorks.Course(steps.subList(gone, steps.size())));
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
                return Optional.of(new MapWorks.Course(on));
            }
        }
        return Optional.empty();
    }

    private boolean same(final MapWorks.Course.Step step, final Spot spot) {
        return step.section().equals(spot.section()) && step.comes().equals(spot.way().comes()) && step.goes().equals(
                spot.way().goes());
    }
}
