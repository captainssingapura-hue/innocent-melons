package melons.innocent.road.sections;

import java.util.ArrayList;
import java.util.List;

/**
 * Ways over a map by way of some of its sections, the shortest from each to the next.
 *
 * @param map the roads
 */
public record Tours(MapWorks map) {

    /**
     * From the first of {@code sections} through each of the others in turn to the last, and through that. Each is
     * come into by its own road's end.
     */
    public MapWorks.Course through(final List<String> sections) {
        final Routes routes = new Routes(map);
        final List<MapWorks.Course.Step> steps = new ArrayList<>();
        for (int k = 1; k < sections.size(); k++) {
            final Routes.Place from = place(sections.get(k - 1));
            final Routes.Place to = place(sections.get(k));
            final List<Routes.Leg> legs = routes.route(from, to).orElseThrow(() -> new IllegalArgumentException(
                    "there is no way from " + from.section() + " to " + to.section())).legs();
            // the last is of the next way, or is gone through at the end
            legs.subList(0, legs.size() - 1).forEach(leg -> steps.add(step(leg)));
            if (k == sections.size() - 1) {
                steps.add(step(legs.getLast()));
            }
        }
        return new MapWorks.Course(steps);
    }

    private MapWorks.Course.Step step(final Routes.Leg leg) {
        return new MapWorks.Course.Step(leg.section(), leg.comes(), leg.goes());
    }

    private Routes.Place place(final String section) {
        if (!map.works().containsKey(section)) {
            throw new IllegalArgumentException("there is no section called " + section);
        }
        return new Routes.Place(section, Way.MAIN, 0);
    }
}
