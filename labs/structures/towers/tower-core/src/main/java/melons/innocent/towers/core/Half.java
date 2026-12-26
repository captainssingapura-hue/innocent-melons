package melons.innocent.towers.core;

/**
 * The two things a panel of a tower's wall is made of, each an existence of its own: its wall, which is whatever is not
 * glass of it, and its pane. They fill one opening and are set by one status, of which each takes its own part.
 */
public enum Half {

    WALL, GLASS;

    /**
     * What this half is in, where the whole panel is set in {@code state}: unglazed, the wall is whole and the pane
     * gone.
     */
    PanelState of(final PanelState state) {
        return state instanceof Unglazed ? this == WALL ? new Intact() : new Nothing() : state;
    }

    /** What one of this half is called on its tower, at {@code where}. */
    String named(final Where where) {
        return this == WALL ? where.toString() : "pane " + where;
    }
}
