package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * A solid ball.
 *
 * @param middle its middle
 * @param reach  how far its surface is from that
 */
public record Ball(Spot middle, double reach) implements Form {

    /** The box round it. */
    public Bounds bounds() {
        return new Bounds(middle, reach);
    }

    @Override
    public boolean bulges() {
        return true;
    }

    @Override
    public Off off(final Spot spot) {
        final Spot from = spot.minus(middle);
        final double far = from.length();
        return new Off(far - reach, far > 1e-9 ? from.times(1 / far) : new Spot(0, 1, 0));
    }
}
