package melons.innocent.core.visibility;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * One square of {@link Squares}: the things in it that it keeps itself, and the four squares half its size it opens
 * into once it keeps more than a few. It knows the box round all that is in it, itself or further down. A thing is in
 * the square its middle is in, and may reach out of it: the box round what a square holds may be larger than the
 * square.
 *
 * @param <T> what a thing is known by
 */
final class Square<T> {

    /** How many things that a smaller square could keep it keeps itself. */
    private static final int FEW = 8;
    /** The smallest a square opens into, centimetres: a hundred things stacked on one spot are not told apart. */
    private static final double FINEST = 1_000;

    private final double across;
    private final double along;
    private final double half;
    private final Map<T, Bounds> own = new LinkedHashMap<>();
    /** The four it opens into, those with nothing in them left empty; none at all, until it opens. */
    private final List<Optional<Square<T>>> smaller = new ArrayList<>();
    private Optional<Bounds> round = Optional.empty();
    private int small;

    /** A square with its middle at {@code across} and {@code along}, reaching {@code half} each way from it. */
    Square(final double across, final double along, final double half) {
        this.across = across;
        this.along = along;
        this.half = half;
    }

    /**
     * Whether what has {@code box} can be in it: its middle there, on the greater edge but not on the least, so that
     * it is in one of four squares and never in two; and no larger than it.
     */
    boolean holds(final Bounds box) {
        final Spot middle = box.middle();
        return middle.across() > across - half && middle.across() <= across + half && middle.along() > along - half
                && middle.along() <= along + half && within(box, 2 * half);
    }

    /** The square twice its size, toward {@code middle}, that has it as one of the four it opens into. */
    Square<T> larger(final Spot middle) {
        final Square<T> twice = new Square<>(across + (middle.across() <= across ? -half : half), along
                + (middle.along() <= along ? -half : half), 2 * half);
        twice.opened();
        twice.smaller.set(twice.which(new Spot(across, 0, along)), Optional.of(this));
        twice.round = round;
        return twice;
    }

    void entered(final T thing, final Bounds box) {
        round = Optional.of(round.map(box::and).orElse(box));
        if (!smaller.isEmpty() && fits(box)) {
            handed(thing, box);
            return;
        }
        own.put(thing, box);
        if (fits(box) && ++small > FEW && half > FINEST) {
            opened();
            final Map<T, Bounds> down = new LinkedHashMap<>();
            own.forEach((one, its) -> {
                if (fits(its)) {
                    down.put(one, its);
                }
            });
            own.keySet().removeAll(down.keySet());
            small = 0;
            down.forEach(this::handed);
        }
    }

    /** {@code thing}, entered with {@code box}, gone; and the boxes it was within made as small as they now can be. */
    void left(final T thing, final Bounds box) {
        if (!smaller.isEmpty() && fits(box)) {
            final int at = which(box.middle());
            final Square<T> one = smaller.get(at).orElseThrow();
            one.left(thing, box);
            if (one.round.isEmpty()) {
                smaller.set(at, Optional.empty());
            }
        } else {
            own.remove(thing);
            small -= fits(box) ? 1 : 0;
        }
        round = Stream.concat(own.values().stream(), smaller.stream().flatMap(Optional::stream).flatMap(one -> one.round
                .stream())).reduce(Bounds::and);
    }

    /** What of it {@code region} has, added to {@code found}. */
    void asked(final Region region, final List<T> found) {
        final Lying lying = round.map(region::lying).orElse(Lying.OUT);
        if (lying == Lying.WHOLLY) {
            all(found);
        } else if (lying == Lying.PARTLY) {
            own.forEach((thing, box) -> {
                if (region.lying(box) != Lying.OUT) {
                    found.add(thing);
                }
            });
            smaller.forEach(one -> one.ifPresent(square -> square.asked(region, found)));
        }
    }

    private void all(final List<T> found) {
        found.addAll(own.keySet());
        smaller.forEach(one -> one.ifPresent(square -> square.all(found)));
    }

    /** Whether what has {@code box} is small enough for one of the four it opens into. */
    private boolean fits(final Bounds box) {
        return within(box, half);
    }

    private boolean within(final Bounds box, final double wide) {
        return box.most().across() - box.least().across() <= wide && box.most().along() - box.least().along() <= wide;
    }

    private void opened() {
        for (int one = 0; one < 4; one++) {
            smaller.add(Optional.empty());
        }
    }

    private int which(final Spot middle) {
        return (middle.across() > across ? 1 : 0) + (middle.along() > along ? 2 : 0);
    }

    private void handed(final T thing, final Bounds box) {
        final int at = which(box.middle());
        if (smaller.get(at).isEmpty()) {
            smaller.set(at, Optional.of(new Square<>(across + (at % 2 == 0 ? -half : half) / 2, along + (at / 2 == 0
                    ? -half : half) / 2, half / 2)));
        }
        smaller.get(at).orElseThrow().entered(thing, box);
    }
}
