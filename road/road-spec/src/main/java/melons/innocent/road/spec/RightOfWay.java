package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** Who goes first where two ways through a junction conflict. */
public sealed interface RightOfWay extends Scalar {

    /** Whoever comes in by one of {@code legs} gives way to whoever does not. */
    record GiveWay(List<String> legs) implements RightOfWay {

        public GiveWay {
            legs = List.copyOf(legs);
            if (legs.isEmpty()) {
                throw new IllegalArgumentException("traffic coming in by some leg gives way");
            }
        }
    }

    /** Signals let them go by turns. */
    record Signals() implements RightOfWay {
    }
}
