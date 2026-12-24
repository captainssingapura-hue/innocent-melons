package melons.innocent.plants.tree;

import java.util.Optional;

/**
 * The kinds of tree there are, each with the habit it grows by, as it stands in winter: all but the pine with no
 * leaves. Each habit's
 * figures are their author's, from no measured tree; they were set by eye against what each kind is known for.
 */
public enum Kind {

    /** An oak grown in the open: a short thick trunk, forking low and wide into heavy boughs, a broad crown. */
    OAK("Oak", new Habit()),

    /**
     * A walnut (核桃, Juglans regia) grown in the open: a short stout trunk, forking low into a few heavy boughs
     * that spread wide into a broad rounded crown, and twigs that end thick and blunt, far stouter than an oak's.
     */
    WALNUT("Walnut", new Habit(270, 38, 1.4, 0.94, 0.8, 40, 0.08, 0.075, 0.75, 0.74, 0, 0)),

    /**
     * A white birch (白桦, Betula platyphylla): a tall slender trunk with one leader running on up through a narrow
     * crown, side boughs climbing steeply from it, and a great many fine twigs that hang at their ends.
     */
    BIRCH("White birch", new Habit(380, 15, 1.25, 0.92, 0.67, 26, 0.07, 0.06, 0.13, 0.9, 0.32, 70)),
    /**
     * A Lombardy poplar (钻天杨, Populus nigra 'Italica'): far the tallest, a column: one leader running straight up,
     * and side boughs leaving it at a narrow angle and climbing close beside it, so the whole is many times as high
     * as it is wide.
     */
    POPLAR("Lombardy poplar", new Habit(260, 34, 1.3, 0.93, 0.72, 18, 0.05, 0.16, 0.25, 0.95, 0, 60)),
    /**
     * A weeping willow (垂柳, Salix babylonica): a short thick trunk forking low into wide boughs, and from them a
     * great many long slender twigs that hang straight down, golden where they are thin.
     */
    WILLOW("Weeping willow", new Habit(260, 36, 1.45, 0.95, 0.8, 42, 0.12, 0.04, 0.32, 0.76, 0.75, 0)),
    /**
     * A plane (悬铃木, Platanus): tall and broad, a heavy straight trunk carrying a high wide crown of stout boughs,
     * its bark in patches of cream, olive and brown.
     */
    PLANE("Plane", new Habit(340, 40, 1.4, 0.95, 0.8, 34, 0.1, 0.07, 0.55, 0.8, 0, 0)),
    /**
     * A rain tree (雨树, Samanea saman) as it stands along Singapore's roads: a stout trunk kept clear to well over a
     * lorry's height, forking there into a few heavy limbs near alike, that spread into a crown wider than the tree is
     * high. Its boughs clear the road under it by the way it grows here, and not by being cut.
     */
    RAIN_TREE("Rain tree", new Habit(560, 45, 1.35, 0.95, 0.78, 34, 0.1, 0.06, 0.8, 0.62, 0, 0)),

    /**
     * A Chinese pine (油松, Pinus tabuliformis) grown old: a straight trunk clear for its lowest stretch, and from it
     * rings of boughs running out nearly level, the longest low in the crown and the topmost nearly as long, so it is
     * flat-topped; its needles all winter, dark green, in flat pads one over another at the ends of its boughs, with
     * trunk and limbs seen between.
     */
    PINE("Chinese pine", new Habit(430, 21, 1.35, 0.95, 0.5, 52, 0.05, 0.42, 0.38, 0.9, 0.14, 112,
            Optional.of(new Whorls(9, 5, 0.1, 460, 0.66, -6, 26))));

    private final String said;
    private final Habit habit;

    Kind(final String said, final Habit habit) {
        this.said = said;
        this.habit = habit;
    }

    /** Its name, in words. */
    public String said() {
        return said;
    }

    /** The habit it grows by. */
    public Habit habit() {
        return habit;
    }

    /** Whether it grows where winters are cold, as the woods without end are. */
    public boolean hardy() {
        return this != RAIN_TREE;
    }

    /** Whether it keeps its leaves all winter: bare, its wood is all there is of it. */
    public boolean evergreen() {
        return habit.whorls().isPresent();
    }

    /** A tree of this kind, the {@code number}th: the same number is the same tree. */
    public Tree tree(final long number) {
        return new Tree(habit, number);
    }
}
