package melons.innocent.core.visibility;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * What is round someone: all within so far of them across and along, a square with them in its middle, however high or
 * low it is, so that someone flying has what is under them.
 *
 * @param middle where they are
 * @param reach  how far it reaches each way from there, in centimetres; it may be endless
 */
public record Around(Spot middle, double reach) implements Region {

    public Around {
        if (!(reach >= 0)) {
            throw new IllegalArgumentException("it reaches some way or none: " + reach);
        }
    }

    @Override
    public Lying lying(final Bounds box) {
        final Spot least = box.least().minus(middle);
        final Spot most = box.most().minus(middle);
        if (least.across() > reach || most.across() < -reach || least.along() > reach || most.along() < -reach) {
            return Lying.OUT;
        }
        return least.across() >= -reach && most.across() <= reach && least.along() >= -reach && most.along() <= reach
                ? Lying.WHOLLY : Lying.PARTLY;
    }
}
