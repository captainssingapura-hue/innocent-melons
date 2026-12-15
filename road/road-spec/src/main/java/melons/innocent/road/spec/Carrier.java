package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Objects;

/**
 * What carries a stretch of road, where it is stated and not left to be derived: in part, the rest completed from what
 * the road asks there, or as a whole, one already designed.
 */
public sealed interface Carrier extends Scalar {

    /**
     * The ground, made up or cut down to the road.
     *
     * @param fill how far out a bank's side runs for each unit down
     * @param cut  how far out a cutting's side runs for each unit up
     */
    record Earthworks(Given<Double> fill, Given<Double> cut) implements Carrier {

        public Earthworks {
            Measure.INSTANCE.above(fill, "a bank's slope");
            Measure.INSTANCE.above(cut, "a cutting's slope");
        }
    }

    /** How a bridge carries what is on it. */
    enum Kind {
        BEAM, ARCH, TRUSS, CABLE_STAYED, SUSPENSION
    }

    /**
     * A bridge, as much of it as is stated. In centimetres.
     *
     * @param kind  how it carries the road
     * @param span  how long its longest span is
     * @param depth how deep its deck is under the road
     * @param piers where each pier stands, so far along the road
     */
    record Bridge(Given<Kind> kind, Given<Double> span, Given<Double> depth, Given<List<Double>> piers)
            implements Carrier {

        public Bridge {
            Objects.requireNonNull(kind, "kind");
            Measure.INSTANCE.above(span, "a bridge's span");
            Measure.INSTANCE.above(depth, "a deck's depth");
            piers = piers.as(List::copyOf);
        }

        /** A bridge, all of it derived. */
        public Bridge() {
            this(new Given.Derived<>(), new Given.Derived<>(), new Given.Derived<>(), new Given.Derived<>());
        }
    }

    /** A bore through the ground. */
    record Tunnel() implements Carrier {
    }

    /** One designed as a whole and kept in a catalogue, {@code called} so there: a real bridge, say. */
    record Kept(String called) implements Carrier {

        public Kept {
            Measure.INSTANCE.named(called, "a structure kept");
        }
    }
}
