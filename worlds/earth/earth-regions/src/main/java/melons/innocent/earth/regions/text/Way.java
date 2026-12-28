package melons.innocent.earth.regions.text;

/** The four ways to go along the edges of cells. A region is always on the right of who goes round it. */
enum Way {

    EAST('e', 0, 1, -1, 0),
    SOUTH('s', 1, 0, 0, 0),
    WEST('w', 0, -1, 0, -1),
    NORTH('n', -1, 0, -1, -1);

    private final char letter;
    private final int down;
    private final int across;
    private final int leftDown;
    private final int leftAcross;

    Way(final char letter, final int down, final int across, final int leftDown, final int leftAcross) {
        this.letter = letter;
        this.down = down;
        this.across = across;
        this.leftDown = leftDown;
        this.leftAcross = leftAcross;
    }

    /** It in a letter. */
    char letter() {
        return letter;
    }

    /** How many rows down one step goes. */
    int down() {
        return down;
    }

    /** How many columns across one step goes. */
    int across() {
        return across;
    }

    /** The row of the cell on the left of a step that begins at the corner north-west of the cell of that row. */
    int leftRow(final int row) {
        return row + leftDown;
    }

    /** The column of that cell. */
    int leftColumn(final int column) {
        return column + leftAcross;
    }

    /** The way after a turn to the right. */
    Way right() {
        return values()[(ordinal() + 1) % values().length];
    }

    /** The way after a turn to the left. */
    Way left() {
        return values()[(ordinal() + values().length - 1) % values().length];
    }
}
