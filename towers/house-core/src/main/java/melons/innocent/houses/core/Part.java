package melons.innocent.houses.core;

import com.example.fxsuite.existence.Elements;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.towers.core.Where;

/**
 * What closes a house in, by its parts, each a kind of thing attached to its frame: the wall that fills the room
 * between two posts and two beams, the pane in a wall's window, the filling of a gable, and the covering of the roof.
 */
public enum Part {

    WALL("infill wall", "wall "), PANE("window pane", "pane "), GABLE("gable infill", "gable "),
    ROOF("roof covering", "roof ");

    private final String kind;
    private final String called;

    Part(final String kind, final String called) {
        this.kind = kind;
        this.called = called;
    }

    /** What the kind of thing is called. */
    public String kind() {
        return kind;
    }

    /** What one of them is called on its house, at {@code where}. */
    public String named(final Where where) {
        return called + where;
    }

    /** What of the {@code name} of one says where it is. */
    String where(final String name) {
        return name.substring(called.length());
    }

    /** What kind of a building's elements it is. */
    Leaf<?> element() {
        return switch (this) {
            case WALL, GABLE -> new Elements.Wall();
            case PANE -> new Elements.Window();
            case ROOF -> new Elements.Roof();
        };
    }
}
