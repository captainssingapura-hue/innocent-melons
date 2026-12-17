package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.SectionValues;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Where a ring goes down under streets that pass over it on the level, said of its sections as elevations are.
 *
 * @param layout the ring and the streets, level
 * @param ring   the ring's roads, by name
 * @param level  the streets
 */
record Dipping(Layout layout, Set<String> ring, Set<String> level) implements Scalar {

    /** How high over the ground such a street lies, and how far under it the ring: a deck and headroom between. */
    private static final Elevation STREET = new Elevation.Relative(Elevation.Level.GROUND, 120);
    private static final Elevation UNDER = new Elevation.Relative(Elevation.Level.GROUND, -540);
    /** How far from a street's line the ring is down already. */
    private static final double NEAR = 900;
    /** How far on from one street to the next it stays down. */
    private static final double ON = 20_000;
    private static final double EVERY = 500;
    private static final double STREETS = 300;

    /** How high they lie. */
    SectionValues<Elevation> elevations() {
        final List<SectionValues.Said<Elevation>> said = new ArrayList<>();
        final List<Pose> streets = level.stream().flatMap(street -> along(layout.lines().get(street)).stream())
                .toList();
        ring.forEach(road -> down(road, streets).forEach(section -> said.add(new SectionValues.Said<>(section,
                UNDER))));
        level.forEach(street -> said.add(new SectionValues.Said<>(new RoadSection(street, 0, layout.lines()
                .get(street).road().length()), STREET)));
        return new SectionValues<>(said);
    }

    private List<RoadSection> down(final String road, final List<Pose> streets) {
        final Alignment line = layout.lines().get(road);
        final List<RoadSection> down = new ArrayList<>();
        for (double s = 0; s + EVERY < line.road().length(); s += EVERY) {
            final Pose at = line.at(s);
            if (streets.stream().anyMatch(there -> Math.hypot(there.x() - at.x(), there.z() - at.z()) < NEAR)) {
                final boolean on = !down.isEmpty() && s - down.getLast().to() < ON;
                down.add(new RoadSection(road, on ? down.removeLast().from() : s, s + EVERY));
            }
        }
        return down;
    }

    private List<Pose> along(final Alignment line) {
        final List<Pose> along = new ArrayList<>();
        for (double s = 0; s <= line.road().length(); s += STREETS) {
            along.add(line.at(s));
        }
        return along;
    }
}
