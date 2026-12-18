package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Elevation;

import java.util.Objects;

/**
 * How high a road is said to lie at a place, by whoever makes its spec: as high as an elevation is, or so far over
 * something that has a height of its own there, the ground or the sea's bed, which the land says. Made into an
 * elevation when the spec is made, so the spec itself has nothing to do with the land. In centimetres.
 */
public sealed interface Height extends Scalar {

    /** What a height may be told from, each as it lies under or over the road there. */
    enum Level {
        GROUND, SEABED, WATER
    }

    /**
     * As high as an elevation.
     *
     * @param elevation it
     */
    record Up(Elevation elevation) implements Height {

        public Up {
            Objects.requireNonNull(elevation, "elevation");
        }

        /** So high. */
        public Up(final double up) {
            this(new Elevation(up));
        }
    }

    /**
     * So far over something else that has a height there, or under it.
     *
     * @param level what
     * @param over  how far over it; under it, below nothing
     */
    record Over(Level level, double over) implements Height {

        public Over {
            Objects.requireNonNull(level, "level");
            if (!Double.isFinite(over)) {
                throw new IllegalArgumentException("a height over something is some way over it: " + over);
            }
        }
    }
}
