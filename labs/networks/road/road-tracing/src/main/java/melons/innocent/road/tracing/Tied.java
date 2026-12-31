package melons.innocent.road.tracing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A loop being fitted, and which of its bends are to be alike: those of one number stay as sharp as each other, and
 * those of none stay no bend at all.
 *
 * @param loop it
 * @param ties the number of each place's bend
 */
record Tied(Loop loop, int[] ties) {

    /** Of a place that does not bend. */
    static final int STRAIGHT = -1;

    /** Every bend by itself, but the first: it begins on a straight. */
    Tied(final Loop loop) {
        this(loop, new int[loop.anchors().size()]);
        Arrays.setAll(ties, k -> k == 0 ? STRAIGHT : k);
    }

    int size() {
        return ties.length;
    }

    /** The numbers there are, each once. */
    List<Integer> numbers() {
        return Arrays.stream(ties).filter(tie -> tie != STRAIGHT).distinct().boxed().toList();
    }

    /** Without the place {@code k}: from the one before it to the next in one. */
    Tied without(final int k) {
        final List<Loop.Anchor> anchors = new ArrayList<>(loop.anchors());
        final Loop.Anchor gone = anchors.remove(k);
        final Loop.Anchor before = anchors.get(k - 1);
        anchors.set(k - 1, new Loop.Anchor(before.bend(), before.length() + gone.length()));
        final int[] left = new int[ties.length - 1];
        Arrays.setAll(left, j -> ties[j < k ? j : j + 1]);
        return new Tied(with(anchors), left);
    }

    /** With no bend at {@code k}, nor wherever it is to be as there. */
    Tied straight(final int k) {
        return tied(ties[k], STRAIGHT, 0);
    }

    /** With the bends at {@code k} and at the next to be alike from now on. */
    Tied alike(final int k) {
        final double one = loop.anchors().get(k).bend();
        final double other = loop.anchors().get(k + 1).bend();
        final Tied once = tied(ties[k + 1], ties[k], (one + other) / 2);
        return once.tied(ties[k], ties[k], (one + other) / 2);
    }

    /** With each piece so many times {@code whole} long, as near as that is. */
    Tied written(final double whole) {
        return new Tied(with(loop.anchors().stream().map(one -> new Loop.Anchor(one.bend(), whole * Math.max(1, Math
                .round(one.length() / whole)))).toList()), ties);
    }

    private Tied tied(final int from, final int to, final double bend) {
        final List<Loop.Anchor> anchors = new ArrayList<>(loop.anchors());
        final int[] next = ties.clone();
        for (int k = 0; k < next.length; k++) {
            if (ties[k] == from) {
                next[k] = to;
                anchors.set(k, new Loop.Anchor(bend, anchors.get(k).length()));
            }
        }
        return new Tied(with(anchors), next);
    }

    private Loop with(final List<Loop.Anchor> anchors) {
        return new Loop(loop.x(), loop.z(), loop.heading(), anchors);
    }

    /**
     * It moved: where it begins and its heading by the first three of {@code by}, then each number's bend, and then
     * the length of each piece, by its share.
     */
    Tied moved(final double[] by) {
        final List<Integer> numbers = numbers();
        final List<Loop.Anchor> anchors = new ArrayList<>();
        for (int k = 0; k < ties.length; k++) {
            final Loop.Anchor one = loop.anchors().get(k);
            final double more = ties[k] == STRAIGHT ? 0 : by[3 + numbers.indexOf(ties[k])];
            // never to nothing, however far it is moved
            anchors.add(new Loop.Anchor(one.bend() + more, one.length() * Math.exp(Math.clamp(by[3 + numbers.size() + k]
                    / one.length(), -0.5, 0.5))));
        }
        return new Tied(new Loop(loop.x() + by[0], loop.z() + by[1], loop.heading() + by[2], anchors), ties);
    }
}
