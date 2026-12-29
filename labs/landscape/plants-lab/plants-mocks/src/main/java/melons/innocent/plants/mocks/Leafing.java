package melons.innocent.plants.mocks;

/**
 * By what a kind of plant opens its leaves and drops them, or comes up and dries, in degree-days: how much warmer than
 * 5 degrees the days have been since the coldest time of the year, all together; and how much colder since leaves began
 * to go: than 15 for a tree, and than 5 for what grows low. The figures are chosen, so that each kind comes out about
 * when it does where it is known.
 *
 * @param opens after how much warmth its leaves come out
 * @param out   after how much they are all out
 * @param turns after how much cold they turn
 * @param bare  after how much it has none left
 */
public record Leafing(double opens, double out, double turns, double bare) {

    /**
     * How it has its leaves after so much warmth and so much cold.
     *
     * @param going whether it is the time of the year when leaves go; else the cold is all that of the winter past
     */
    public InLeaf after(final boolean going, final double warmth, final double cold) {
        if (!going && cold < bare) {
            // no winter to drop its leaves for
            return InLeaf.FULL;
        }
        if (warmth < opens || going && cold >= bare) {
            return InLeaf.BARE;
        }
        if (going) {
            return cold < turns ? InLeaf.FULL : InLeaf.TURNING;
        }
        return warmth < out ? InLeaf.OPENING : InLeaf.FULL;
    }
}
