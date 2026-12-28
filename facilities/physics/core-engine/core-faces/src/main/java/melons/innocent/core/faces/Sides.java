package melons.innocent.core.faces;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;

/** The six sides of a box, each facing out of it. */
record Sides(Bounds box) {

    List<Side> all() {
        final Spot low = box.least();
        final Spot high = box.most();
        final Spot wide = new Spot(high.across() - low.across(), 0, 0);
        final Spot tall = new Spot(0, high.up() - low.up(), 0);
        final Spot deep = new Spot(0, 0, high.along() - low.along());
        return List.of(side(low, wide, deep, new Spot(0, -1, 0)), side(low.plus(tall), wide, deep, new Spot(0, 1, 0)),
                side(low, tall, deep, new Spot(-1, 0, 0)), side(low.plus(wide), tall, deep, new Spot(1, 0, 0)),
                side(low, wide, tall, new Spot(0, 0, -1)), side(low.plus(deep), wide, tall, new Spot(0, 0, 1)));
    }

    private Side side(final Spot from, final Spot one, final Spot other, final Spot faces) {
        return new Side(List.of(from, from.plus(one), from.plus(one).plus(other), from.plus(other)), faces);
    }
}
