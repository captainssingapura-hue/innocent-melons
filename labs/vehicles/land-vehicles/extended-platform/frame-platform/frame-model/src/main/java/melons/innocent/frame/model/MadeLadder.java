package melons.innocent.frame.model;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.frame.spec.LadderFrame;
import melons.innocent.parts.core.Assembled;

/** A ladder frame of any kind, made from its figures: each kind of vehicle has its own. */
public interface MadeLadder {

    /** Its figures. */
    LadderFrame frame();

    /** It put together: the ground at nought, and the front axle's line at nought along, or a trailer's pin. */
    Assembled assembled();

    /** The same, {@code part} {@code centimetres} thick: as wide and as deep outside, so only its walls change. */
    MadeLadder thickened(Leaf<?> part, double centimetres);

    /**
     * {@code built} with this frame's parts in place of those of the same names in it, all else where it was: for a
     * frame whose steel alone is thicker or thinner, as big outside as it was.
     */
    default Assembled in(final Assembled built) {
        return new Within(assembled()).in(built);
    }
}
