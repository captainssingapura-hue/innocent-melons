package melons.innocent.core.driving.balance;

import java.util.Optional;
import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Lie;

/**
 * Where a motorcycle comes to on its road in a tick, kept within the road's edges: so far along the line the road is
 * told by, so far to the right of it, and so far turned off its heading, carried on as its turning and its speed have
 * it and as the road bends under it. The edge is a barrier where the road has one and the pavement's edge where it has
 * none, the same to this engine: the pavement's edge, less as far as the machine reaches. Coming to it, the going
 * into it is taken away, a share of the going along it is lost as it was come at squarely, and its heading is brought
 * along it. At either end of the road it stops. Any machine kept on a road that states itself is kept so: a car as
 * well as a motorcycle.
 *
 * @param reach how far the machine reaches either side of its middle, in metres
 */
public record Kept(double reach) {

    /** How much of its going along an edge a motorcycle loses for coming at it square on: as much again as it keeps. */
    private static final double LOSES = 0.5;
    /** How near the middle of a bend's circle it is ever taken to be, as a share of the radius. */
    private static final double INSIDE = 0.05;

    /**
     * Where it comes to from {@code own}, turning {@code yaw}, going {@code speed} for {@code seconds}, on
     * {@code course}, which lies as {@code lie} where it was.
     */
    Moved moved(final Leant own, final Lie lie, final Course course, final double speed, final double yaw,
                final double seconds) {
        return moved(own.along(), own.aside(), own.off(), lie, course, speed, yaw, seconds);
    }

    /**
     * Where it comes to from so far {@code from} along the road's middle, {@code beside} to the right of it and
     * {@code turned} off its heading, turning {@code yaw}, going {@code speed} for {@code seconds}, on {@code course},
     * which lies as {@code lie} where it was.
     */
    public Moved moved(final double from, final double beside, final double turned, final Lie lie,
                       final Course course, final double speed, final double yaw, final double seconds) {
        final double flat = speed * Math.cos(Math.atan(lie.climb()));
        double off = turned + yaw * seconds;
        final double gone = flat * Math.cos(off) / Math.max(INSIDE, 1 - lie.bend() * beside) * seconds;
        double aside = beside + flat * Math.sin(off) * seconds;
        off -= lie.bend() * gone;
        double along = from + gone;
        double going = speed;
        if (along > course.length() || along < 0) {
            along = Math.clamp(along, 0, course.length());
            going = 0;
        }
        final Lie there = course.at(along);
        final double rightmost = there.rightmost(reach);
        final double leftmost = there.leftmost(reach);
        Optional<Met> met = Optional.empty();
        if (aside > rightmost || aside < leftmost) {
            final double side = aside > rightmost ? 1 : -1;
            final double square = Math.abs(Math.sin(off));
            if (side * Math.sin(off) > 0) {
                final double kept = going * Math.abs(Math.cos(off)) * (1 - LOSES * square);
                met = Optional.of(new Met(side > 0, Math.asin(square), going, kept));
                going = kept;
                off = Math.cos(off) >= 0 ? 0 : Math.PI;
            }
            aside = side > 0 ? rightmost : leftmost;
        }
        return new Moved(along, aside, Math.IEEEremainder(off, 2 * Math.PI), going, met);
    }

    /**
     * Where a motorcycle comes to on its road, and whether it came to an edge.
     *
     * @param along how far along the road's middle it is
     * @param aside how far to the right of it
     * @param off   how far its heading is turned off the road's
     * @param speed how fast it goes after
     * @param met   the edge it came to, if it came to one
     */
    public record Moved(double along, double aside, double off, double speed, Optional<Met> met) {
    }
}
