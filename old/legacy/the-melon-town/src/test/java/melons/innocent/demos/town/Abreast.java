package melons.innocent.demos.town;

import melons.innocent.road.bridge.Helix;
import melons.innocent.road.surface.Course;
import melons.innocent.road.surface.Placed;
import melons.innocent.road.surface.Straight;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a spot is against a road's course: how far along the course the place abreast of it is, and how far to the
 * course's right the spot lies from there. A course says where its line is so far along; this is that asked the
 * other way about, worked out for each kind of course there is: a straight one, a helix, which passes a spot once
 * for each of its turns, and either placed, turned and moved. A course of another kind is refused.
 *
 * @param course the course
 */
record Abreast(Course course) {

    /**
     * A place on a course abreast of a spot.
     *
     * @param far   how far along the course it is
     * @param aside how far to the course's right the spot is from it
     */
    record Passing(double far, double aside) {
    }

    /** Each place on the course abreast of the spot so far across and along: none, where the course does not reach. */
    List<Passing> of(final double across, final double along) {
        if (course instanceof Placed<?> placed) {
            // the spot as the course itself has it, before it was turned and moved
            final double dx = across - placed.across();
            final double dz = along - placed.along();
            final double cos = Math.cos(placed.turn());
            final double sin = Math.sin(placed.turn());
            return new Abreast(placed.course()).of(dx * cos - dz * sin, dx * sin + dz * cos);
        }
        if (course instanceof Straight straight) {
            final double far = along + straight.length() / 2;
            return far < 0 || far > straight.length() ? List.of() : List.of(new Passing(far, across));
        }
        if (course instanceof Helix helix) {
            return round(helix, across, along);
        }
        throw new IllegalArgumentException("a course that is straight, a helix, or either placed: " + course);
    }

    /** A helix passes a spot once a turn: each time, as far along as that turn, and as far inside its line. */
    private List<Passing> round(final Helix helix, final double across, final double along) {
        final double out = Math.hypot(across, along);
        final double whole = 2 * Math.PI;
        final double first = ((Math.atan2(along, -across) % whole) + whole) % whole;
        final List<Passing> passes = new ArrayList<>();
        for (double angle = first; angle <= helix.turns() * whole; angle += whole) {
            passes.add(new Passing(angle * helix.radius(), helix.radius() - out));
        }
        return passes;
    }
}
