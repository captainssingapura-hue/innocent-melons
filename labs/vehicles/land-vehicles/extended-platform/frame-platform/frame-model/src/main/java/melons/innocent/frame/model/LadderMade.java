package melons.innocent.frame.model;

import melons.innocent.frame.spec.ContainerTrailerFrame;
import melons.innocent.frame.spec.LadderFrame;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.parts.core.Assembled;

/**
 * A ladder frame of any kind, made from its figures.
 *
 * @param frame the frame's figures
 */
public record LadderMade(LadderFrame frame) {

    /** It put together: the ground at nought, and the front axle's line at nought along, or a trailer's pin. */
    public Assembled assembled() {
        return switch (frame) {
            case final PickupFrame pickup -> new FrameSoFar(pickup).assembled();
            case final TruckFrame truck -> new TruckLadder(truck).assembled();
            case final ContainerTrailerFrame trailer -> new TrailerLadder(trailer).assembled();
        };
    }

    /**
     * {@code built} with this frame's parts in place of those of the same names in it, all else where it was: for a
     * frame whose steel alone is thicker or thinner, as big outside as it was.
     */
    public Assembled in(final Assembled built) {
        return new Within(assembled()).in(built);
    }
}
