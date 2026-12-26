package melons.innocent.bodyshop.spec;

/**
 * A bed's headboard: four posts ahead of its deck, the inner two before its sills and the outer two before its side
 * rails, a bar along their tops, and a sheet on them with slots to see back through.
 *
 * @param high    how high its top is over the floor
 * @param half    how far out it goes
 * @param post    a post's section
 * @param inner   how far out the inner posts are
 * @param outer   and the outer ones
 * @param top     the section of the bar along the top
 * @param windows the slots in it
 */
public record BedHead(double high, double half, BoxSection post, double inner, double outer, BoxSection top,
                      Windows windows) {

    /**
     * Rows of slots between its posts.
     *
     * @param low   how high the lowest row's middle is over the floor
     * @param apart how far each row is over the last
     * @param rows  how many rows
     * @param slot  how high a slot is
     * @param clear how far a slot ends short of the posts
     */
    public record Windows(double low, double apart, int rows, double slot, double clear) {
    }

    /** As high over the floor as the law asks, four feet. */
    BedHead() {
        this(121.92, 129, new BoxSection(8, 8), 40, 120, new BoxSection(5, 5), new Windows(66, 8, 6, 4, 8));
    }
}
