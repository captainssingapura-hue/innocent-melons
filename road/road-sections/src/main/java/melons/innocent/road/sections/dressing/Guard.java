package melons.innocent.road.sections.dressing;

import hue.captains.singapura.tao.ontology.Scalar;

/** What stands beyond an edge of a road to keep its traffic on it. That nothing does is one of the things to say. */
public sealed interface Guard extends Scalar {

    /** Nothing. */
    record Nothing() implements Guard {
    }

    /**
     * A steel rail on posts, pressed in two ribs.
     *
     * @param high  how high its top is over the edge of the pavement, in centimetres
     * @param broad how broad the rail is, from its top down
     * @param apart how far apart its posts are
     */
    record Rail(double high, double broad, double apart) implements Guard {

        public Rail {
            if (!(high > broad && broad > 0 && apart > 0)) {
                throw new IllegalArgumentException("a rail stands clear of the ground on posts some way apart: " + high
                        + ", " + broad + ", " + apart);
            }
        }
    }

    /**
     * Concrete, its foot wider than its top.
     *
     * @param high how high it is over the edge of the pavement, in centimetres
     * @param wide how wide its foot is
     */
    record Concrete(double high, double wide) implements Guard {

        public Concrete {
            if (!(high > 0 && wide > 0)) {
                throw new IllegalArgumentException("a barrier is some way high and wide: " + high + ", " + wide);
            }
        }
    }
}
