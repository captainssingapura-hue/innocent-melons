package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/** What says where a junction is and how high. */
public sealed interface Heights extends Scalar {

    /**
     * One road going through it, its surface unbroken, the arms meeting its edges.
     *
     * @param road which, by name
     * @param at   how far along it, in centimetres
     */
    record Through(String road, double at) implements Heights {

        public Through {
            Measure.INSTANCE.named(road, "the road through a junction");
            Measure.INSTANCE.least(at, "how far along it a junction is");
        }
    }

    /**
     * No road before another: its middle at a place, every arm's line through it, all near one plane.
     *
     * @param x     how far across the map its middle is, in centimetres
     * @param z     how far along it
     * @param up    how high
     * @param plane how the plane rises; unless stated, as suits its roads' own slopes best
     */
    record Level(double x, double z, double up, Given<Rise> plane) implements Heights {

        public Level {
            Measure.INSTANCE.some(x, "across the map");
            Measure.INSTANCE.some(z, "along the map");
            Measure.INSTANCE.some(up, "a height");
            Objects.requireNonNull(plane, "plane");
        }
    }

    /**
     * How a plane rises.
     *
     * @param across rise over run going across the map
     * @param along  rise over run going along it
     */
    record Rise(double across, double along) implements Scalar {

        public Rise {
            Measure.INSTANCE.some(across, "a rise across");
            Measure.INSTANCE.some(along, "a rise along");
        }
    }
}
