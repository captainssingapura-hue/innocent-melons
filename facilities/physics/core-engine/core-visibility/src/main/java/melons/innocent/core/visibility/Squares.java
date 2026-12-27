package melons.innocent.core.visibility;

import melons.innocent.core.index.Bounds;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where the things of a wide world are, for asking which of them are in a large part of it: a tree of squares, each
 * opening into the four half its size where it has more than a few things, and each knowing the box round all it
 * holds, however high or deep that goes. A square wholly out of what is asked about is passed over with all it holds,
 * and one wholly in it is taken with all it holds, so only what lies along its edge is asked one by one. What is near
 * and what is in view are asked of the same squares.
 *
 * <p>It is for what stays where it is: a thing comes and goes, and to move it is to have it go and come. What is
 * always moving is better kept apart and asked each by itself. Which things touch which is not for this but for the
 * spatial index, which is finer and splits what is above from what is below. It is asked, and told, from one thread at
 * a time.
 *
 * @param <T> what a thing is known by, no two alike
 */
public final class Squares<T> {

    /** How far the first square reaches each way, centimetres; larger ones are made round it as they are wanted. */
    private static final double FIRST = 100_000;

    private final Map<T, Bounds> boxes = new HashMap<>();
    private Optional<Square<T>> largest = Optional.empty();

    /** {@code thing} come, all of it within {@code box}: better a box too large than one too small. */
    public Squares<T> entered(final T thing, final Bounds box) {
        if (boxes.putIfAbsent(thing, box) != null) {
            throw new IllegalArgumentException(thing + " is here already");
        }
        Square<T> square = largest.orElseGet(() -> new Square<>(first(box.middle().across()), first(box.middle()
                .along()), FIRST));
        while (!square.holds(box)) {
            square = square.larger(box.middle());
        }
        square.entered(thing, box);
        largest = Optional.of(square);
        return this;
    }

    /** The middle of the first square: on a grid, so that every edge there will be is a number told exactly. */
    private double first(final double at) {
        return (Math.floor(at / FIRST / 2) + 0.5) * 2 * FIRST;
    }

    /** {@code thing} gone; one that is not here is refused. */
    public Squares<T> left(final T thing) {
        final Bounds box = boxes.remove(thing);
        if (box == null) {
            throw new IllegalArgumentException(thing + " is not here");
        }
        largest.orElseThrow().left(thing, box);
        return this;
    }

    /** Everything whose box is in {@code region}, or partly: the same, in the same order, however often it is asked. */
    public List<T> within(final Region region) {
        final List<T> found = new ArrayList<>();
        largest.ifPresent(square -> square.asked(region, found));
        return found;
    }

    /** How many things are here. */
    public int count() {
        return boxes.size();
    }
}
