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

    /**
     * A wall of concrete with a fence of steel on it, wires along posts, as beside a race track. The wall is
     * flat, and square to the road however that leans, so that whoever comes to it is against it with a whole side and
     * slides along it; the fence is upright.
     *
     * @param wall  how high the wall is over the edge of the pavement, in centimetres
     * @param wide  how thick it is
     * @param high  how high the fence goes on over that
     * @param apart how far apart its posts are
     */
    record Fenced(double wall, double wide, double high, double apart) implements Guard {

        public Fenced {
            if (!(wall > 0 && wide > 0 && high > 0 && apart > 0)) {
                throw new IllegalArgumentException("a wall is some way high and thick, and its fence some way high, on "
                        + "posts some way apart: " + wall + ", " + wide + ", " + high + ", " + apart);
            }
        }
    }
}
