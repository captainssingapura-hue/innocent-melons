package melons.innocent.workspace.model;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * The room of a window, or a part of it: a pane, or a split of two rooms. Its panes are numbered from nothing in the
 * order they are met, the first part of a split before the second; its splits so too, a split before those in it.
 */
public sealed interface Room permits Pane, Split {

    /** Its panes, in their order. */
    List<Pane> panes();

    /** How many splits there are in it. */
    int splits();

    /** It with whatever {@code made} makes of its pane numbered {@code pane} in that pane's place. */
    Room with(int pane, Function<Pane, Room> made);

    /** It with the first part of its split numbered {@code split} having {@code share} of that split's room. */
    Room shared(int split, double share);

    /** It with no pane that has no tabs, a split giving way to the part that is left; nothing, where none is left. */
    Optional<Room> tidied();
}
