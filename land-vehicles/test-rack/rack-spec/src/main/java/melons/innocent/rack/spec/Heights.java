package melons.innocent.rack.spec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * How far each post is up from half way, in centimetres, down less than nought: an axle at a time from the front.
 *
 * @param left  under the left wheels
 * @param right under the right ones
 */
public record Heights(List<Double> left, List<Double> right) {

    public Heights {
        left = List.copyOf(left);
        right = List.copyOf(right);
        if (left.size() != right.size()) {
            throw new IllegalArgumentException("a post on each side: " + left.size() + ", " + right.size());
        }
    }

    /** Every post of {@code axles} half way up. */
    public Heights(final int axles) {
        this(Collections.nCopies(axles, 0.0), Collections.nCopies(axles, 0.0));
    }

    /** The same, the post under the left wheel of axle {@code k} {@code up}. */
    public Heights left(final int k, final double up) {
        return new Heights(with(left, k, up), right);
    }

    /** The same, the post under the right wheel of axle {@code k} {@code up}. */
    public Heights right(final int k, final double up) {
        return new Heights(left, with(right, k, up));
    }

    /** The same, both posts of axle {@code k} {@code up}. */
    public Heights both(final int k, final double up) {
        return left(k, up).right(k, up);
    }

    private List<Double> with(final List<Double> all, final int k, final double up) {
        final List<Double> changed = new ArrayList<>(all);
        changed.set(k, up);
        return changed;
    }
}
