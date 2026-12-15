package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/** What a road's end is at. */
public sealed interface End extends Scalar {

    /** Nothing: the road is as long as its sections, and ends where they do. */
    record Free() implements End {
    }

    /** A place on the map, the road heading the way its sections run there. */
    record Placed(Pose at) implements End {

        public Placed {
            Objects.requireNonNull(at, "at");
        }
    }

    /**
     * A gate of something fixed: an arm of a junction, where its approach leaves off, or a landmark's end.
     *
     * @param piece the junction or the landmark, by name
     * @param gate  which of its gates, by name
     */
    record Gate(String piece, String gate) implements End {

        public Gate {
            Measure.INSTANCE.named(piece, "what a gate is of");
            Measure.INSTANCE.named(gate, "a gate");
        }
    }

    /** The road's own start: it goes round, a roundabout's ring or a track. Its far end's only. */
    record Round() implements End {
    }
}
