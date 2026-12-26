package melons.innocent.demos.town;

import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.road.surface.Course;
import melons.innocent.road.surface.Section;
import melons.innocent.road.surface.Strip;

import java.util.Optional;

/**
 * A road's pavement as a surface to walk on, had by asking the road itself: its section, which says how high its
 * top is so far from its middle, swept along its course, which says where its line is and how high so far along.
 * Over a spot it is as high as the course is at the place abreast of it, and the section's top that far aside,
 * wherever a paved strip of the section lies there. It is so for any road laid so, a street, a ramp, a viaduct or
 * a spiral, whose turns pass one over another: of those, the one at or under a height is told. Nothing of it is
 * said by hand; it is as smooth as the road is.
 *
 * <p>It belongs beside the road works, for any place to have, and is here until it is wanted elsewhere.
 *
 * @param provider what provides it
 * @param world    what kind of sub-world its provider belongs to
 * @param section  the road across
 * @param course   the road's line, where it is in the world
 * @param lift     how far over where its course says it is the road is set down, in centimetres
 * @param grip     how well it grips, of one
 */
record Swept(String provider, Leaf<?> world, Section section, Course course, double lift, double grip)
        implements Walkable {

    /** How high and how far down the highest of all is looked for, where no height is said. */
    private static final double ANYWHERE = 1e9;
    /** How far along its course its climb is measured over, in centimetres. */
    private static final double NEAR = 10;

    @Override
    public Optional<Footing> at(final double across, final double along) {
        return under(across, along, ANYWHERE, 2 * ANYWHERE);
    }

    @Override
    public Optional<Footing> under(final double across, final double along, final double from, final double reach) {
        Optional<Footing> best = Optional.empty();
        for (final Abreast.Passing passing : new Abreast(course).of(across, along)) {
            if (!paved(passing.aside())) {
                continue;
            }
            final double high = course.at(passing.far()).up() + section.top(passing.aside()) + lift;
            if (high <= from && high >= from - reach && (best.isEmpty() || high > best.get().high())) {
                best = Optional.of(new Footing(high, grip, faces(passing)));
            }
        }
        return best;
    }

    /** Whether a paved strip of the section, a lane or a shoulder, lies so far aside. */
    private boolean paved(final double aside) {
        for (int strip = 0; strip < section.strips().size(); strip++) {
            final Strip laid = section.strips().get(strip);
            if (laid.paved() && aside >= section.edge(strip) && aside <= section.edge(strip) + laid.wide()) {
                return true;
            }
        }
        return false;
    }

    /** Which way the pavement faces there: climbing as its course climbs, falling from its middle to each side. */
    private Spot faces(final Abreast.Passing passing) {
        final double far = Math.min(passing.far(), course.length() - NEAR);
        final Point here = course.at(far);
        final double climbs = (course.at(far + NEAR).up() - here.up()) / NEAR;
        final double heading = course.heading(far);
        final double falls = -section.fall() * Math.signum(passing.aside());
        // ahead along the course is (sin, cos) of its heading, and its right (cos, -sin)
        final double byAcross = climbs * Math.sin(heading) + falls * Math.cos(heading);
        final double byAlong = climbs * Math.cos(heading) - falls * Math.sin(heading);
        return new Spot(-byAcross, 1, -byAlong).unit();
    }
}
