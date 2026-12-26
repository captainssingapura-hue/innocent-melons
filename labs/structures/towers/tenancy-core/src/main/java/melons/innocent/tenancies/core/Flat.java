package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.index.Bounds;
import melons.innocent.shophouses.core.Signs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The standard flat, of one level, let in any room wide enough: a wall across its front with a window in it, or a
 * balcony within its room before a glazed wall; its sides closed where its building leaves them open; and a partition
 * across it a little behind its middle, with a doorway in it, so it has a room before and one behind. It has no way in
 * from the street and no board.
 *
 * @param balcony whether it fronts its street with a balcony rather than a window
 */
public record Flat(boolean balcony) implements Standard {

    /** How wide a room it wants at the least, how much of it a window takes, and from how high to how high. */
    private static final double LEAST = 250;
    private static final double SHARE = 0.55;
    private static final double SILL = 90;
    private static final double HEAD = 230;
    /** How deep a balcony is, and how much of the width its door takes. */
    private static final double DEEP = 120;
    private static final double DOOR = 0.6;
    /** Where its partition stands, of its depth behind its front; how thick it is, and its doorway's width. */
    private static final double BEHIND = 0.55;
    private static final double THICK = 10;
    private static final double WAY = 90;

    @Override
    public String said() {
        return balcony ? "a flat with a balcony" : "a flat with a window";
    }

    @Override
    public List<String> problems(final Room room, final Kept kept, final Levels levels) {
        final List<String> problems = new ArrayList<>();
        if (levels.tops().size() != 1) {
            problems.add("a flat is of one level, and this room is of " + levels.tops().size());
        }
        problems.addAll(new Layout(room, kept, levels).narrow("a flat", LEAST));
        return problems;
    }

    @Override
    public Map<Attribute, ValueObject> given(final Tenancy kind, final Room room, final Kept kept,
                                             final Levels levels) {
        final List<String> problems = problems(room, kept, levels);
        if (!problems.isEmpty()) {
            throw new IllegalArgumentException(said() + " cannot be had there: " + String.join("; ", problems));
        }
        final Layout layout = new Layout(room, kept, levels);
        return Map.of(kind.room(), room, kind.kept(), kept, kind.levels(), levels, kind.front(), balcony
                ? new Front.Balcony(DEEP, DOOR) : new Front.Windowed(SHARE, SILL, HEAD), kind.stair(),
                new Stair.None(), kind.sign(), new Signage(new Signs.Board("", 1, 1, 1)), kind.fitout(),
                new Fitout.Partitioned(partition(layout)));
    }

    /** Its partition across it, either side of its doorway, in pieces round whatever is kept there. */
    private List<Bounds> partition(final Layout layout) {
        final double along = layout.face() + BEHIND * layout.deep();
        final double middle = (layout.x0() + layout.x1()) / 2;
        final double low = layout.levels().tops().getFirst();
        final double high = layout.over(0);
        final List<Bounds> all = new ArrayList<>(layout.without(layout.box(layout.x0() + Sides.THICK, middle
                - WAY / 2, low, high, along, along + THICK)));
        all.addAll(layout.without(layout.box(middle + WAY / 2, layout.x1() - Sides.THICK, low, high, along,
                along + THICK)));
        return all;
    }
}
