package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Climbing;

import java.util.Optional;

/**
 * A figure going over surfaces, as one tick leaves it.
 *
 * @param feet  where its feet are, which come up and down to the surface's height in a little while
 * @param going how it goes over the ground, in centimetres a second
 * @param on    the surface it is on, as it is there; of a move under way, the one it left
 * @param under the move under way, if it is in the middle of one: a stride across or a climb
 * @param ahead the surface ahead as last read, if it was
 */
public record Going(Spot feet, Spot going, Found on, Optional<Under> under, Optional<Section> ahead) {

    /** A move that takes a while. */
    public sealed interface Under {

        /** Across a gap. */
        record Across(Striding striding) implements Under {
        }

        /** Up onto something. */
        record Up(Climbing climbing, Found onto) implements Under {
        }
    }

    /** Come onto {@code on} with its feet at {@code feet}, going so, with nothing read ahead. */
    public Going(final Spot feet, final Spot going, final Found on) {
        this(feet, going, on, Optional.empty(), Optional.empty());
    }

    /** Where its feet would be if they were already down on its surface. */
    public Spot stood() {
        return new Spot(feet.across(), on.high(), feet.along());
    }
}
