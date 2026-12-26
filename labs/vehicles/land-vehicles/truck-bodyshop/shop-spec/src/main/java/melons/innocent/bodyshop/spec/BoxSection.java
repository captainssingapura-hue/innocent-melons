package melons.innocent.bodyshop.spec;

/**
 * A hollow bar's section, outside: a box with rounded corners.
 *
 * @param wide  how wide it is, the way it faces
 * @param deep  how deep, square to that
 * @param round how round its corners are
 */
public record BoxSection(double wide, double deep, double round) {

    public BoxSection {
        if (round <= 0 || Math.min(wide, deep) <= 2 * round) {
            throw new IllegalArgumentException("a box with rounded corners, not " + wide + " by " + deep + ", "
                    + round);
        }
    }

    /** One whose corners are as round as most are. */
    BoxSection(final double wide, final double deep) {
        this(wide, deep, 0.8);
    }
}
