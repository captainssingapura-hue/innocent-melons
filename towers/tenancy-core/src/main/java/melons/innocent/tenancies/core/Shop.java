package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.shophouses.core.Signs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The standard plain shop, of one level, let in any room wide enough for its way in: glazed across its front, or
 * shuttered, with its way in in the middle under its board, and nothing in it but its sides closed where its building
 * leaves them open.
 *
 * @param board     its board: its name and colour
 * @param shuttered whether a shutter stands each side of its way in in place of glass
 */
public record Shop(Signs.Board board, boolean shuttered) implements Standard {

    /** How wide its way in is, how high its fascia begins, the least room under the ceiling, and the least width. */
    private static final double DOOR = 140;
    private static final double HEAD = 300;
    private static final double OVER = 60;
    private static final double LEAST = 200;

    @Override
    public String said() {
        return "a plain shop, " + board.name();
    }

    @Override
    public List<String> problems(final Room room, final Kept kept, final Levels levels) {
        final List<String> problems = new ArrayList<>();
        if (levels.tops().size() != 1) {
            problems.add("a plain shop is of one level, and this room is of " + levels.tops().size());
        }
        problems.addAll(new Layout(room, kept, levels).narrow("a plain shop", LEAST));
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
        final double middle = (layout.x0() + layout.x1()) / 2;
        final double head = Math.min(HEAD, layout.over(0) - OVER);
        return Map.of(kind.room(), room, kind.kept(), kept, kind.levels(), levels, kind.front(), shuttered
                ? new Front.Shuttered(DOOR, middle, head) : new Front.Glazed(DOOR, middle, head), kind.stair(),
                new Stair.None(), kind.sign(), board, kind.fitout(), new Fitout.Bare());
    }
}
