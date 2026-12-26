package melons.innocent.core.moves;

/**
 * Who picks among the moves there are: a figure left to itself, or someone playing it. It is asked when the figure has
 * come to where a move other than following or stepping begins, and goes on that way.
 */
public interface Controller {

    /**
     * Whether the figure takes {@code move}; not taken, it goes aside where it can and else stands.
     *
     * @param aside whether it could go on at no more than a slant, past what is before it
     */
    boolean takes(Move move, boolean aside);
}
