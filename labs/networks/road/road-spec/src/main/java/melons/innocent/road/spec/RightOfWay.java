package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** Who goes first where two ways through a junction conflict. */
public sealed interface RightOfWay extends Scalar {

    /** Whoever comes in by one of {@code arms} gives way to whoever does not. */
    record GiveWay(List<String> arms) implements RightOfWay {

        public GiveWay {
            arms = List.copyOf(arms);
            if (arms.isEmpty()) {
                throw new IllegalArgumentException("traffic coming in by some arm gives way");
            }
        }
    }

    /** Signals let them go by turns. */
    record Signals() implements RightOfWay {
    }
}
