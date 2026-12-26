package melons.innocent.plants.bench;

/**
 * How the trees on show are drawn: each a copy of its grown tree at its stage, in a few draws for any number, as a
 * wood draws them; or all as one mesh, every tree's finest wood merged ahead into one, as grown, as a far tile of a
 * wood might be baked; or as one mass, worked out by rule from where its trees stand; or each as its impostor, a card.
 * Each stands beside the same as grown alike, to be held against it by eye and by cost.
 */
public enum Joined {
    APART("Each tree on its own, as copies"),
    AS_ONE("All as one mesh, as grown"),
    /** Grown for how far off it is, and not merged from its trees: {@link melons.innocent.plants.walk.Massed}. */
    EVEN("As one mass by rule, alike all over"),
    CARPET("As one mass by rule, crowns told on its top"),
    TRUNKS("As one mass by rule, and its trunks"),
    /**
     * A card to a tree, turned to the eye, with the tree pictured on it: {@link melons.innocent.plants.walk.Impostors}.
     */
    IMPOSTOR("Each tree on its own, as its impostor, a pine's cut out"),
    SEEN_THROUGH("Each tree on its own, as its impostor, all seen through");

    private final String title;

    Joined(final String title) {
        this.title = title;
    }

    /** Whether it is one mass by rule, and no tree's own mesh. */
    public boolean massed() {
        return this == EVEN || this == CARPET || this == TRUNKS;
    }

    /** Whether each tree is drawn by itself, and not all of them as one thing. */
    public boolean apart() {
        return this == APART || pictured();
    }

    /** Whether each tree is its impostor. */
    public boolean pictured() {
        return this == IMPOSTOR || this == SEEN_THROUGH;
    }

    /** What it is called in the bench's window. */
    public String title() {
        return title;
    }
}
