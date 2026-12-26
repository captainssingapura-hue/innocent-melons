package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * One of the strips a road is made of across, by its name: the same strip all along the road, however wide it is at
 * each section, and nothing wide where it is not there ({@link Laid}).
 */
public sealed interface Strip extends Scalar {

    /** What it is called, its own on its road. */
    String name();

    /** Whether traffic goes along the road the way its sections run, or against them. */
    enum Way {
        WITH, AGAINST
    }

    /** Driven on, one way. */
    record Lane(String name, Way way) implements Strip {

        public Lane {
            Measure.INSTANCE.named(name, "a lane");
            if (way == null) {
                throw new IllegalArgumentException("traffic goes along a lane one way");
            }
        }
    }

    /** Paved and kept clear, beside the lanes. */
    record Shoulder(String name) implements Strip {

        public Shoulder {
            Measure.INSTANCE.named(name, "a shoulder");
        }
    }

    /** Raised along an edge, {@code rise} centimetres over what is inside it. */
    record Kerb(String name, double rise) implements Strip {

        public Kerb {
            Measure.INSTANCE.named(name, "a kerb");
            Measure.INSTANCE.above(rise, "a kerb's rise");
        }
    }

    /** Walked on. */
    record Footway(String name) implements Strip {

        public Footway {
            Measure.INSTANCE.named(name, "a footway");
        }
    }

    /** A low wall keeping traffic in, or one way from the other, {@code high} centimetres. */
    record Barrier(String name, double high) implements Strip {

        public Barrier {
            Measure.INSTANCE.named(name, "a barrier");
            Measure.INSTANCE.above(high, "a barrier's height");
        }
    }
}
