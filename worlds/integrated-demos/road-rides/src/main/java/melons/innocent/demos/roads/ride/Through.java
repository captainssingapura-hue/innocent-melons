package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import melons.innocent.core.driving.Across;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;

/**
 * The places gone through in a section by one of its lanes, about a metre apart. One with two ends is told across by
 * its own edges. At a fork or a junction the road has no two edges that are the same all through: there it goes to
 * either side of the lane for as far as its surface does.
 *
 * @param map   the roads
 * @param datum how high the land's height of nothing is as they are told, in centimetres
 */
record Through(MapWorks map, double datum) {

    private static final double APART = 100;
    private static final double METRE = 100;
    /** How far to either side a surface is followed, how finely, and by how much it may step and be the same one. */
    private static final double FURTHEST = 8;
    private static final double FINE = 0.5;
    private static final double STEP = 0.12;

    /** Those of the {@code k}th section of {@code course}, gone through by {@code way}. */
    Eased.Gone gone(final MapWorks.Course course, final int k, final Way way) {
        final Works works = map.works().get(course.steps().get(k).section());
        // where one ends its surface goes on in the next, so it is looked for in those on either side as well
        final List<Works> round = course.steps().subList(Math.max(0, k - 1), Math.min(course.steps().size(), k + 2))
                .stream().map(step -> map.works().get(step.section())).toList();
        return new Eased.Gone(works instanceof PlainWorks plain ? between(plain, way) : works.path(way, APART).stream()
                .map(line -> over(round, line)).toList(), works instanceof Lengthwise,
                        works instanceof PlainWorks);
    }

    private List<Place> between(final PlainWorks works, final Way way) {
        final boolean against = way.comes().equals(Way.AGAINST);
        final List<List<Pose>> sides = works.sides(APART);
        final List<Pose> left = against ? sides.get(1).reversed() : sides.get(0);
        final List<Pose> right = against ? sides.get(0).reversed() : sides.get(1);
        final List<Pose> line = works.path(way, APART);
        final List<Place> places = new ArrayList<>();
        for (int k = 0; k < left.size(); k++) {
            places.add(between(left.get(k), right.get(k), line.get(Math.min(k, line.size() - 1))));
        }
        return places;
    }

    private Place between(final Pose left, final Pose right, final Pose line) {
        final double wide = Math.hypot(right.x() - left.x(), right.z() - left.z());
        final double sideX = (right.x() - left.x()) / wide;
        final double sideZ = (right.z() - left.z()) / wide;
        final double in = (line.x() - left.x()) * sideX + (line.z() - left.z()) * sideZ;
        final double tilt = (left.up() - right.up()) / wide;
        return new Place(line.x() / METRE, line.z() / METRE, (left.up() - in * tilt - datum) / METRE, sideX, sideZ, in
                / METRE, (wide - in) / METRE, tilt, Optional.of(new Across(left.x() / METRE, left.z() / METRE, (left
                        .up() - datum) / METRE, right.x() / METRE, right.z() / METRE, (right.up() - datum) / METRE, line
                                .x() / METRE, line.z() / METRE)));
    }

    private Place over(final List<Works> round, final Pose line) {
        final double heading = Math.toRadians(line.heading());
        final double sideX = Math.cos(heading);
        final double sideZ = -Math.sin(heading);
        final double left = reaches(round, line, -sideX, -sideZ);
        final double right = reaches(round, line, sideX, sideZ);
        final double near = Math.min(1, left);
        final double far = Math.min(1, right);
        final double tilt = (high(round, line, -near * sideX, -near * sideZ) - high(round, line, far * sideX, far
                * sideZ)) / METRE / (near + far);
        return new Place(line.x() / METRE, line.z() / METRE, (line.up() - datum) / METRE, sideX, sideZ, left, right,
                tilt);
    }

    /** How far the surface goes on from the line that way, in metres: as far as it is there, and all one. */
    private double reaches(final List<Works> round, final Pose line, final double x, final double z) {
        double last = line.up() / METRE;
        double reached = FINE;
        for (double off = FINE; off <= FURTHEST; off += FINE) {
            final OptionalDouble there = nearest(round, line, off * x, off * z, last * METRE);
            if (there.isEmpty() || Math.abs(there.getAsDouble() / METRE - last) > STEP) {
                break;
            }
            last = there.getAsDouble() / METRE;
            reached = off;
        }
        return reached;
    }

    private double high(final List<Works> round, final Pose line, final double x, final double z) {
        return nearest(round, line, x, z, line.up()).orElse(line.up());
    }

    /** How high the surface is so many metres off the line, the one nearest to a height where there are more. */
    private OptionalDouble nearest(final List<Works> round, final Pose line, final double x, final double z,
                                   final double up) {
        return round.stream().flatMap(works -> works.heights(line.x() + x * METRE, line.z() + z * METRE).stream())
                .min(Comparator.comparingDouble(high -> Math.abs(high - up))).map(OptionalDouble::of)
                .orElseGet(OptionalDouble::empty);
    }
}
