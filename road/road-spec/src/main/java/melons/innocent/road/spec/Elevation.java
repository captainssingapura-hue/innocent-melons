package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * How high a section of a road lies, its surface along its line, where that is said and not left to be derived from
 * what it crosses and the standard it is built to: for a reason there is no deriving, such as what had to be dug under.
 * In centimetres, up above nothing and down below it.
 */
public sealed interface Elevation extends Scalar {

    /** What an elevation may be told from, each as it lies under or over the road there. */
    enum Level {
        GROUND, SEABED, WATER
    }

    /**
     * So high, wherever the land is.
     *
     * @param up how high, from where heights are told from
     */
    record Absolute(double up) implements Elevation {

        public Absolute {
            Measure.INSTANCE.some(up, "an elevation");
        }
    }

    /**
     * So far over something else that has a height there, or under it.
     *
     * @param level what
     * @param over  how far over it; under it, below nothing
     */
    record Relative(Level level, double over) implements Elevation {

        public Relative {
            Objects.requireNonNull(level, "level");
            Measure.INSTANCE.some(over, "an elevation");
        }
    }
}
