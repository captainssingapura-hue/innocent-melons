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
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Where a ring goes down under streets that pass over it on the level, said of its sections as elevations are.
 *
 * @param layout the ring and the streets, level
 * @param ring   the ring's roads, by name
 * @param level  the streets, level all along
 * @param on  and those that are so only over the ring, and go on from there as they will
 */
record Dipping(Layout layout, Set<String> ring, Set<String> level, Set<String> on) implements Scalar {

    /** How high over the ground such a street lies, and how far under it the ring: a deck and headroom between. */
    private static final Elevation STREET = new Elevation.Relative(Elevation.Level.GROUND, 120);
    private static final double UNDER = -540;
    private static final double RAISED = 120;
    private static final double DECK = 120;
    /** How far from a street's line the ring is down already. */
    private static final double NEAR = 900;
    /** How far from the ring's lines a street is over it that goes on. */
    private static final double OVER = 2_000;
    /** How far on from one street to the next it stays down. */
    private static final double ON = 20_000;
    private static final double EVERY = 500;
    private static final double STREETS = 300;

    /** How high they lie. */
    SectionValues<Elevation> elevations() {
        final List<SectionValues.Said<Elevation>> said = new ArrayList<>();
        final List<Pose> streets = Stream.concat(level.stream(), on.stream()).flatMap(street -> along(layout.lines()
                .get(street)).stream()).toList();
        ring.forEach(road -> down(road, streets).forEach(section -> said.add(new SectionValues.Said<>(section,
                under(road)))));
        level.forEach(street -> said.add(new SectionValues.Said<>(new RoadSection(street, 0, layout.lines()
                .get(street).road().length()), STREET)));
        on.forEach(street -> over(street).ifPresent(section -> said.add(new SectionValues.Said<>(section, STREET))));
        return new SectionValues<>(said);
    }

    /** How far under the ground a road of the ring goes: as far as its headroom says, where it says, and a deck. */
    private Elevation under(final String road) {
        return new Elevation.Relative(Elevation.Level.GROUND, layout.network().road(road).orElseThrow().headroom()
                .stated().map(headroom -> RAISED - headroom - DECK).orElse(UNDER));
    }

    /** As much of {@code street} as is over the ring, and a little more. */
    private Optional<RoadSection> over(final String street) {
        final Alignment line = layout.lines().get(street);
        final List<Pose> round = ring.stream().flatMap(road -> along(layout.lines().get(road)).stream()).toList();
        double first = Double.POSITIVE_INFINITY;
        double last = 0;
        for (double s = 0; s <= line.road().length(); s += EVERY) {
            final Pose at = line.at(s);
            if (round.stream().anyMatch(there -> Math.hypot(there.x() - at.x(), there.z() - at.z()) < OVER)) {
                first = Math.min(first, s);
                last = s;
            }
        }
        return last > first ? Optional.of(new RoadSection(street, first, last)) : Optional.empty();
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
