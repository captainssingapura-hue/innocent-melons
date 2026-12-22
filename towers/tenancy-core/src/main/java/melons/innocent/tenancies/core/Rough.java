package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.shophouses.core.Signs;

import java.util.List;
import java.util.Map;

/**
 * A tenancy said roughly, by what it is used for and the name on its board, and no more: its room is a space of its
 * own to be in, of any size and over any storeys, and nothing is fitted out in it yet; the building's own front, floors
 * and all it has there are kept as they are, and its board, where it has a name, stands clear before the building's
 * front across the top of its lowest storey. A tourist centre on a tower's lower floors, or a hotel over them, before
 * either is designed.
 *
 * @param use   what it is used for, in a few words
 * @param board the board with its name; a blank name, none
 */
public record Rough(String use, Signs.Board board) implements Standard {

    /** How far before the room's face its board stands, clear of a curtain wall. */
    private static final double PROUD = 80;

    /** With no board. */
    public Rough(final String use) {
        this(use, new Signs.Board("", 1, 1, 1));
    }

    @Override
    public String said() {
        return board.name().isBlank() ? use : use + ", " + board.name();
    }

    @Override
    public List<String> problems(final Room room, final Kept kept, final Levels levels) {
        return List.of();
    }

    @Override
    public Map<Attribute, ValueObject> given(final Tenancy kind, final Room room, final Kept kept,
                                             final Levels levels) {
        return Map.of(kind.room(), room, kind.kept(), kept, kind.levels(), levels, kind.front(), new Front.Kept(PROUD),
                kind.stair(), new Stair.None(), kind.sign(), new Signage(board), kind.fitout(), new Fitout.Bare());
    }

    @Override
    public boolean fronts() {
        return false;
    }
}
