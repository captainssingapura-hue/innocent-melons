package melons.innocent.demos.town;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.subworld.Slabs;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.SubWorlds;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.UnaryOperator;

/**
 * A block of flats' floors as surfaces to walk on, read from its design's pieces. A piece is a slab where it is
 * thin and broad both ways; the slabs whose tops are level with each other are one floor. So the floor of the open
 * ground storey is one, each storey's another, the roof the highest, and each stair's landing a small one between.
 * A storey's slab and the finish laid on it, two centimetres over it, are one floor: the finish's.
 */
record Storeys() {

    /** How thick a slab is at most, and how broad at least the narrower way, in centimetres. */
    private static final double THICK = 45;
    private static final double BROAD = 80;
    /** How far over a slab its finish lies at most, in centimetres. */
    private static final double FINISH = 3;
    /** How well a floor grips, of one. */
    private static final double GRIP = 1;

    /**
     * The floors of the block called {@code name}, the lowest first: its design's pieces {@code design}, in the
     * design's own frame, of which the slabs of each level are taken to where the block stands by {@code placed}.
     */
    List<Walkable> of(final String name, final List<Bounds> design, final UnaryOperator<List<Bounds>> placed) {
        final Map<Long, List<Bounds>> levels = new TreeMap<>();
        for (final Bounds piece : design) {
            final double wide = piece.most().across() - piece.least().across();
            final double deep = piece.most().along() - piece.least().along();
            if (piece.most().up() - piece.least().up() <= THICK && Math.min(wide, deep) >= BROAD) {
                levels.computeIfAbsent(Math.round(piece.most().up() * 10), level -> new ArrayList<>()).add(piece);
            }
        }
        // a slab with its finish laid on it is one floor, the finish's: the slab under it is left out
        final List<Long> tops = new ArrayList<>(levels.keySet());
        for (int under = 0; under + 1 < tops.size(); under++) {
            if (tops.get(under + 1) - tops.get(under) <= FINISH * 10) {
                levels.remove(tops.get(under));
            }
        }
        final List<Walkable> floors = new ArrayList<>();
        int level = 0;
        for (final Map.Entry<Long, List<Bounds>> slabs : levels.entrySet()) {
            final double high = slabs.getKey() / 10.0;
            final String called = level == 0 ? "its ground floor" : level == levels.size() - 1 ? "its roof"
                    : String.format(java.util.Locale.ENGLISH, "its floor %.2f m up", high / 100);
            floors.add(new Slabs(name + ", " + called, new SubWorlds.BlockOfFlats(), high,
                    placed.apply(slabs.getValue()), GRIP));
            level++;
        }
        return floors;
    }
}
