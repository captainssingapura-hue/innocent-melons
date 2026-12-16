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
}
