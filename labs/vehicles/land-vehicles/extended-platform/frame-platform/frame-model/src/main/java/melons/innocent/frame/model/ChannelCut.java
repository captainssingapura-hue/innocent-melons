package melons.innocent.frame.model;

import java.util.List;

/**
 * A channel cut across at one place: the corners of its outside, from its top flange's edge round its web to its bottom
 * flange's edge, and of its inside, each across the sheet from the outside's own.
 *
 * @param outside its outside
 * @param inside  its inside
 */
record ChannelCut(List<Skin.Corner> outside, List<Skin.Corner> inside) {

    /** How many flats each of its two bends is drawn in. */
    static final int BENT = 6;
    /** Which piece of its outside, counted from the top flange's edge, is its web. */
    static final int WEB = BENT + 1;
}
