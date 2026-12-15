package melons.innocent.road.objects;

import com.example.fxsuite.avatar.build.Point;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.sheet.Line;
import melons.innocent.road.surface.Course;
import melons.innocent.terrain.Ground;

import java.util.Optional;

/**
 * What holds a deck up, as objects, each one of the three kinds a road's structure is made of: laid along the
 * deck's line under it, as a pier's cap or a beam; standing upright on the ground, as a column; or laid along the
 * line on a foot, solid from the ground up to the deck's underside, as an abutment or a low plinth.
 *
 * @param course the road's course, for where the ground is asked
 * @param line   the same as the core's line, which the pieces are laid along
 * @param depth  how deep the deck is under the line
 * @param ground the ground it all stands on
 */
record Upheld(Course course, Line line, double depth, Ground ground) {

    /** How little of a plinth there may be and it still be made, in centimetres. */
    private static final double LEAST = 1;

    /** How high the ground is so far along the course and so far aside of it. */
    double ground(final double s, final double x) {
        final Point at = course.beside(s, x, 0);
        return ground.height(at.across(), at.along());
    }

    /** How high the deck's underside is so far along. */
    double under(final double s) {
        return course.at(s).up() - depth;
    }

    /** A piece laid along the line under the deck: so deep, its top the deck's underside. */
    Piece laid(final String name, final double x0, final double x1, final double s0, final double s1,
               final double deep) {
        return new Piece(name, new Laid(line, s0, s1, x0, x1, -depth - deep, -depth),
                new Placed(new Spot(0, 0, 0)));
    }

    /** A column standing on the ground so far along and aside, turned as the course heads there, up to a height. */
    Piece upright(final String name, final double s, final double x, final double across, final double along,
                  final double top) {
        final Point at = course.beside(s, x, 0);
        final double foot = ground.height(at.across(), at.along());
        return new Piece(name, new Box(across, top - foot, along), new Placed(
                new Spot(at.across(), (foot + top) / 2, at.along()), new Turn(new Spot(0, 1, 0), course.heading(s))));
    }

    /** A piece solid from the lowest ground under it up to the deck's underside; none, where that is no height. */
    Optional<Piece> footed(final String name, final double x0, final double x1, final double s0, final double s1) {
        double foot = Double.POSITIVE_INFINITY;
        for (final double s : new double[] {s0, s1}) {
            for (final double x : new double[] {x0, (x0 + x1) / 2, x1}) {
                foot = Math.min(foot, ground(s, x));
            }
        }
        return Math.min(under(s0), under(s1)) - foot < LEAST ? Optional.empty()
                : Optional.of(new Piece(name, new Laid(line, s0, s1, x0, x1, -depth - LEAST, -depth).footed(foot),
                        new Placed(new Spot(0, 0, 0))));
    }
}
