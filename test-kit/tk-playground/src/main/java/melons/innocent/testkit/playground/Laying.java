package melons.innocent.testkit.playground;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.sheet.Straight;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * A lane laid out from its beginning, in what a surface ahead is made of: level for so far, sloping, up or down at
 * once, or not there. Each stretch of level or slope is a thing of its own. At nothing high, level is the ground.
 */
final class Laying {

    /** How far a lane reaches to each side of its middle. */
    private static final double HALF = 150;
    /** How far in from the beginning a figure starts, and from the end it has finished. */
    private static final double IN = 120;
    /** How thick a slope's slab is, a plank, and a wall. */
    private static final double THICK = 20;
    private static final double PLANK = 8;
    private static final double WALL = 20;

    private final String name;
    private final double across;
    private final double first;
    private final double from;
    private final List<Piece> pieces = new ArrayList<>();
    private double along;
    private double up;
    private Optional<Spot> finish = Optional.empty();

    /** A lane called {@code name}, its middle so far {@code across}, beginning so far {@code along} and {@code up}. */
    Laying(final String name, final double across, final double along, final double up) {
        this.name = name;
        this.across = across;
        this.along = along;
        this.first = along;
        this.from = up;
        this.up = up;
    }

    private String next() {
        return name + ", piece " + (pieces.size() + 1);
    }

    /** Level for {@code far}: a block from the ground up, or the ground itself. */
    Laying level(final double far) {
        if (up > 0) {
            pieces.add(new Piece.Block(next(), new Bounds(new Spot(across - HALF, 0, along),
                    new Spot(across + HALF, up, along + far)), Made.CONCRETE));
        }
        along += far;
        return this;
    }

    /** Sloping for {@code far} over the ground, to {@code high} higher. */
    Laying slope(final double far, final double high) {
        pieces.add(new Piece.Along(next(), new Laid(new Straight(new Spot(across, up, along), 0, far, high / far), 0,
                far, -HALF, HALF, -THICK, 0), Made.ASPHALT));
        along += far;
        up += high;
        return this;
    }

    /** Up by {@code high} at once, or down. */
    Laying riser(final double high) {
        up += high;
        return this;
    }

    /** A plank so wide for {@code far}, rising by {@code high} over it, with nothing under it or beside it. */
    Laying plank(final double far, final double wide, final double high) {
        pieces.add(new Piece.Along(next(), new Laid(new Straight(new Spot(across, up, along), 0, far, high / far), 0,
                far, -wide / 2, wide / 2, -PLANK, 0), Made.TIMBER));
        along += far;
        up += high;
        return this;
    }

    /**
     * Two planks side by side for {@code far}, each so wide, so far {@code apart}, the middle of the lane between
     * them, and the right one higher by {@code high}.
     */
    Laying twin(final double far, final double wide, final double apart, final double high) {
        for (final int side : new int[] {-1, 1}) {
            final double middle = side * (apart + wide) / 2;
            pieces.add(new Piece.Along(next(), new Laid(new Straight(new Spot(across, up + (side > 0 ? high : 0),
                    along), 0, far, 0), 0, far, middle - wide / 2, middle + wide / 2, -PLANK, 0), Made.TIMBER));
        }
        along += far;
        return this;
    }

    /** A thin wall standing {@code high} over what is before it: the lane is over once a figure is on top of it. */
    Laying wall(final double high) {
        pieces.add(new Piece.Block(next(), new Bounds(new Spot(across - HALF, 0, along),
                new Spot(across + HALF, up + high, along + WALL)), Made.CONCRETE));
        finish = Optional.of(new Spot(across, up + high, along + WALL / 2));
        along += WALL;
        return this;
    }

    /** Nothing there for {@code wide}. */
    Laying gap(final double wide) {
        along += wide;
        return this;
    }

    /** The lane as laid, walked from its beginning to its end. */
    Lane lane(final Function<Measures, Outcome> expecting) {
        return new Lane(name, pieces, new Spot(across, from, first + IN), 
                finish.orElse(new Spot(across, up, along - IN)), expecting);
    }
}
