package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Still;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * The water of a real place as the land-cover map marks it, as sheets to be drawn: every 10 m square the map has as
 * water, those that touch gathered into one water, each square a piece lying on the land as it is there and a little
 * over it. The map says where water is and nothing of how deep; a spot is taken to be the deeper the further it is
 * from the shore, by a rough figure, which is what its colour goes by. No bed is dug: the land under it is as it was,
 * so whoever walks there walks on the land and through the sheet. A first sight of the waters, not their model.
 *
 * @param place the place
 * @param cover the land-cover map
 */
record SeenWaters(Place place, CoverGrid cover) {

    /** How large a square of the map is taken to be, in metres. */
    private static final double APART = 10;
    /** How far over the land a sheet lies, and how much deeper it is taken to be a square further from the shore. */
    private static final double LIFT = 35;
    private static final double DEEPER = 70;
    private static final double DEEPEST = 400;
    /** How much what the map has as one water may climb on the whole, of how far it goes: some 30 degrees. */
    private static final double STEEPEST = 0.58;
    /** So few squares are no river but a pool, which lies nearly level: some 17 degrees, by heights 30 m apart. */
    private static final int POOL = 12;
    private static final double LEVEL = 0.3;

    private int columns() {
        return (int) (place.wide() / APART);
    }

    private int rows() {
        return (int) (place.deep() / APART);
    }

    /** The waters, each where {@code high} says the land is, in centimetres from the land's middle and its base. */
    List<Still.Lying> waters(final DoubleBinaryOperator high) {
        if (!cover.known()) {
            return List.of();
        }
        final int[] far = shore();
        final boolean[] taken = new boolean[far.length];
        final List<Still.Lying> waters = new ArrayList<>();
        final Deque<Integer> next = new ArrayDeque<>();
        for (int first = 0; first < far.length; first++) {
            if (far[first] > 0 && !taken[first]) {
                final List<Still.Wet> pieces = new ArrayList<>();
                taken[first] = true;
                next.push(first);
                while (!next.isEmpty()) {
                    final int at = next.pop();
                    pieces.add(piece(at, far, high));
                    for (int beside = 0; beside < 9; beside++) {
                        final int to = beside(at, beside % 3 - 1, beside / 3 - 1);
                        if (to >= 0 && far[to] > 0 && !taken[to]) {
                            taken[to] = true;
                            next.push(to);
                        }
                    }
                }
                if (lies(pieces)) {
                    waters.add(new Still.Lying(pieces.getFirst().corners().getFirst(), pieces));
                }
            }
        }
        return waters;
    }

    /**
     * Whether so many squares can be a water at all: what the map has as one on a slope is a wall's shadow. Heights
     * have a river's gorge steeper than its water, so only what is steep on the whole is taken for none.
     */
    private boolean lies(final List<Still.Wet> pieces) {
        double steep = 0;
        for (final Still.Wet piece : pieces) {
            final List<Spot> corners = piece.corners();
            steep += Math.hypot(corners.get(2).up() - corners.get(0).up(), corners.get(3).up() - corners.get(1).up())
                    / (APART * 100 * Math.sqrt(2));
        }
        return steep / pieces.size() < (pieces.size() > POOL ? STEEPEST : LEVEL);
    }

    /** The square beside one, so many across and along; none, off the place. */
    private int beside(final int at, final int across, final int along) {
        final int column = at % columns() + across;
        final int row = at / columns() + along;
        return column < 0 || row < 0 || column >= columns() || row >= rows() ? -1 : row * columns() + column;
    }

    /** How many squares each square of water is from the shore, the shore's own being one: nothing, for land. */
    private int[] shore() {
        final int[] far = new int[columns() * rows()];
        final List<Integer> wet = new ArrayList<>();
        for (int at = 0; at < far.length; at++) {
            far[at] = cover.at(place.north((at / columns() + 0.5) * APART - place.deep() / 2), place.east((at
                    % columns() + 0.5) * APART - place.wide() / 2)) == Cover.WATER ? Integer.MAX_VALUE : 0;
            if (far[at] > 0) {
                wet.add(at);
            }
        }
        boolean changed = true;
        while (changed) {
            changed = false;
            for (final int at : wet) {
                {
                    int least = Integer.MAX_VALUE - 1;
                    for (int way = 0; way < 4; way++) {
                        final int to = beside(at, way == 0 ? -1 : way == 1 ? 1 : 0, way == 2 ? -1 : way == 3 ? 1 : 0);
                        least = Math.min(least, to < 0 ? 0 : far[to]);
                    }
                    if (least + 1 < far[at]) {
                        far[at] = least + 1;
                        changed = true;
                    }
                }
            }
        }
        return far;
    }

    /** A square of water as a piece: its corners on the land and a little over it, each as deep as what is round it. */
    private Still.Wet piece(final int at, final int[] far, final DoubleBinaryOperator high) {
        final List<Spot> corners = new ArrayList<>();
        final List<Double> deep = new ArrayList<>();
        for (final int[] corner : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}}) {
            final double across = ((at % columns() + corner[0]) * APART - place.wide() / 2) * 100;
            final double along = ((at / columns() + corner[1]) * APART - place.deep() / 2) * 100;
            corners.add(new Spot(across, high.applyAsDouble(across, along) + LIFT, along));
            int least = Integer.MAX_VALUE;
            for (int round = 0; round < 4; round++) {
                final int to = beside(at, corner[0] - round % 2, corner[1] - round / 2);
                least = Math.min(least, to < 0 ? 0 : far[to]);
            }
            deep.add(Math.min(DEEPEST, least * DEEPER));
        }
        return new Still.Wet(corners, Arrays.asList(deep.toArray(new Double[0])));
    }
}
