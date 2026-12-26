package melons.innocent.road.objects;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.sheet.Line;
import melons.innocent.core.sheet.Round;
import melons.innocent.road.bridge.Helix;
import melons.innocent.road.surface.Course;
import melons.innocent.road.surface.Placed;
import melons.innocent.road.surface.Straight;

/**
 * A road's course as a line of the core's: the same line, so far along it the same place and the same heading,
 * said in the core's own terms. A road's course says where the line is so far along it; the core's line says
 * that and also how far along it a spot is, which is what an object laid along it must answer. A straight course
 * and a helix are known, each turned and moved as the road placed it, however often; a course of any other curve
 * is refused.
 *
 * @param course the road's course
 */
public record Lined(Course course) {

    /** The course as the core's line. */
    public Line line() {
        return of(course, 0, 0, 0);
    }

    /** {@code within}, turned by {@code turn} and then moved so far across and along, as the core's line. */
    private Line of(final Course within, final double turn, final double across, final double along) {
        return switch (within) {
            case Placed<?> placed -> of(placed.course(), turn + placed.turn(),
                    across + placed.across() * Math.cos(turn) + placed.along() * Math.sin(turn),
                    along - placed.across() * Math.sin(turn) + placed.along() * Math.cos(turn));
            // a straight course lies along from half its length behind its middle
            case Straight straight -> new melons.innocent.core.sheet.Straight(new Spot(
                    across - straight.length() / 2 * Math.sin(turn), straight.level(),
                    along - straight.length() / 2 * Math.cos(turn)), Math.toDegrees(turn), straight.length(),
                    straight.grade());
            // a helix starts to the left of its middle heading along, and turns to its right
            case Helix helix -> new Round(new Spot(across, helix.level(), along), helix.radius(),
                    Math.toDegrees(turn) - 90, helix.turns(), helix.rise());
            default -> throw new IllegalArgumentException("a course no spot can yet be found on: " + within);
        };
    }
}
