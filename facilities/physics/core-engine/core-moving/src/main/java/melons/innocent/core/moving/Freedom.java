package melons.innocent.core.moving;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;

/**
 * The one way a part of a thing can move in it: how far it has, as one number, and where that puts it. How it comes to
 * have moved so far is nothing to it.
 */
public sealed interface Freedom {

    /** The least and the most it can have moved. */
    double least();

    double most();

    /** How a part that has moved {@code far} lies where it lay before, in the frame of what it is a part of. */
    Frame moved(double far);

    /** The box round everywhere that {@code box} can come to. */
    Bounds swept(Bounds box);

    /**
     * Slides straight.
     *
     * @param way   the way, one long
     * @param least the least it can have slid, in centimetres
     * @param most  the most
     */
    record Slides(Spot way, double least, double most) implements Freedom {

        public Slides {
            way = way.unit();
        }

        @Override
        public Frame moved(final double far) {
            return new Frame(way.times(far));
        }

        @Override
        public Bounds swept(final Bounds box) {
            final Spot back = way.times(least);
            final Spot on = way.times(most);
            return new Bounds(box.least().plus(back), box.most().plus(back))
                    .and(new Bounds(box.least().plus(on), box.most().plus(on)));
        }
    }

    /**
     * Turns about an upright line, all the way round.
     *
     * @param about a spot of the line
     */
    record Turns(Spot about) implements Freedom {

        @Override
        public double least() {
            return 0;
        }

        @Override
        public double most() {
            return 360;
        }

        @Override
        public Frame moved(final double far) {
            final Turn turned = new Turn(new Spot(0, 1, 0), Math.toRadians(far));
            return new Frame(about.minus(turned.turned(about)), turned);
        }

        @Override
        public Bounds swept(final Bounds box) {
            final double out = Math.hypot(Math.max(Math.abs(box.least().across() - about.across()),
                    Math.abs(box.most().across() - about.across())), Math.max(Math.abs(box.least().along()
                    - about.along()), Math.abs(box.most().along() - about.along())));
            return new Bounds(new Spot(about.across() - out, box.least().up(), about.along() - out),
                    new Spot(about.across() + out, box.most().up(), about.along() + out));
        }
    }

    /**
     * Goes along a course: a line through some spots, straight from each to the next, that the part follows, turned
     * about the upright as the course heads and never tipped, as what hangs from a rope hangs plumb however the rope
     * climbs. How far it has moved is how far along the course it is, from its first spot, where it lies as it was
     * made. A course that closes goes on from its last spot to its first, and any distance is taken round it.
     *
     * @param course the spots, in the frame of what it is a part of, two or more
     * @param closed whether it goes on from its last spot to its first
     */
    record Follows(java.util.List<Spot> course, boolean closed) implements Freedom {

        public Follows {
            course = java.util.List.copyOf(course);
            if (course.size() < 2) {
                throw new IllegalArgumentException("a course goes from one spot to another");
            }
        }

        /** How long the course is, all of it. */
        public double length() {
            double length = 0;
            for (int at = 1; at < course.size() + (closed ? 1 : 0); at++) {
                length += course.get(at % course.size()).minus(course.get(at - 1)).length();
            }
            return length;
        }

        @Override
        public double least() {
            return closed ? -Double.MAX_VALUE : 0;
        }

        @Override
        public double most() {
            return closed ? Double.MAX_VALUE : length();
        }

        /** Where the course is so far along it, and which way it heads there over the ground, as a unit. */
        public Spot[] at(final double far) {
            final double whole = length();
            double left = closed ? (far % whole + whole) % whole : Math.clamp(far, 0, whole);
            final int pieces = course.size() - (closed ? 0 : 1);
            for (int piece = 0; piece < pieces; piece++) {
                final Spot from = course.get(piece);
                final Spot leg = course.get((piece + 1) % course.size()).minus(from);
                final double length = leg.length();
                if (left <= length || piece == pieces - 1) {
                    final Spot level = new Spot(leg.across(), 0, leg.along());
                    return new Spot[] {from.plus(leg.times(length == 0 ? 0 : Math.min(1, left / length))),
                            level.length() == 0 ? new Spot(0, 0, 1) : level.unit()};
                }
                left -= length;
            }
            return new Spot[] {course.getFirst(), new Spot(0, 0, 1)};
        }

        @Override
        public Frame moved(final double far) {
            final Spot[] first = at(0);
            final Spot[] now = at(far);
            // turned about the upright from the way it headed at first to the way it heads now
            final double round = Math.atan2(first[1].along() * now[1].across() - first[1].across() * now[1].along(),
                    first[1].across() * now[1].across() + first[1].along() * now[1].along());
            Turn turned = new Turn(new Spot(0, 1, 0), round);
            if (turned.turned(first[1]).minus(now[1]).length() > 1e-6) {
                turned = new Turn(new Spot(0, 1, 0), -round);
            }
            return new Frame(now[0].minus(turned.turned(first[0])), turned);
        }

        @Override
        public Bounds swept(final Bounds box) {
            final Spot first = course.getFirst();
            final double reach = Math.max(box.least().minus(first).length(), box.most().minus(first).length());
            Bounds all = null;
            for (final Spot spot : course) {
                final Bounds here = new Bounds(new Spot(spot.across() - reach, spot.up() - reach, spot.along()
                        - reach), new Spot(spot.across() + reach, spot.up() + reach, spot.along() + reach));
                all = all == null ? here : all.and(here);
            }
            return all;
        }
    }
}
