package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * A solid of another's shape, so many times its size every way from its frame's middle.
 *
 * @param of    the shape
 * @param times how many times its size it is
 */
public record Scaled(Form of, double times) implements Form {

    public Scaled {
        if (!(times > 0)) {
            throw new IllegalArgumentException("a solid is of some size: " + times);
        }
    }

    @Override
    public Off off(final Spot spot) {
        final Off off = of.off(spot.times(1 / times));
        return new Off(off.far() * times, off.out());
    }

    @Override
    public boolean bulges() {
        return of.bulges();
    }

    @Override
    public Form within(final Bounds box) {
        return new Scaled(of.within(new Bounds(box.least().times(1 / times), box.most().times(1 / times))), times);
    }
}
