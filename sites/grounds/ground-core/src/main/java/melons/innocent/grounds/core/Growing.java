package melons.innocent.grounds.core;

/**
 * The sorts of thing that grow on a land as stand-ins: trees one by one, and a patch of ground ten metres each way
 * of whatever grows low. They say what grows where, plainly, and nothing of how it grows.
 */
public enum Growing {
    BROADLEAF(true), PALE_BROADLEAF(true), CONIFER(true), SHRUBS(false), GRASS(false), CABBAGE(false),
    LETTUCE(false), CAULIFLOWER(false), TOMATO(false), MAIZE(false), POTATO(false);

    private final boolean tree;

    Growing(final boolean tree) {
        this.tree = tree;
    }

    /** Whether it is one tree; else a patch of ground. */
    public boolean tree() {
        return tree;
    }
}
