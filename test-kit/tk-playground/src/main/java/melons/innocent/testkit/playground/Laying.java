package melons.innocent.testkit.playground;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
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

    private final String name;
    private final double across;
    private final double first;
    private final double from;
    private final List<Piece> pieces = new ArrayList<>();
    private double along;
    private double up;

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
                    new Spot(across + HALF, up, along + far))));
        }
        along += far;
        return this;
    }

    /** Sloping for {@code far} over the ground, to {@code high} higher. */
    Laying slope(final double far, final double high) {
        pieces.add(new Piece.Ramp(next(), new Spot(across, up, along), new Spot(across, up + high, along + far),
                HALF));
        along += far;
        up += high;
        return this;
    }

    /** Up by {@code high} at once, or down. */
    Laying riser(final double high) {
        up += high;
        return this;
    }

    /** Nothing there for {@code wide}. */
    Laying gap(final double wide) {
        along += wide;
        return this;
    }

    /** The lane as laid, walked from its beginning to its end. */
    Lane lane(final Function<Measures, Outcome> expecting) {
        return new Lane(name, pieces, new Spot(across, from, first + IN), new Spot(across, up, along - IN), expecting);
    }
}
