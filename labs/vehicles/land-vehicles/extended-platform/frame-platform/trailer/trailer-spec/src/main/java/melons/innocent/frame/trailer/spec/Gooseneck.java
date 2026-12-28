package melons.innocent.frame.trailer.spec;

/**
 * How a trailer's beams step up at their front to a shallow neck over what draws it, as places along the frame ahead
 * of its pin, and behind that less than nought. In centimetres.
 *
 * @param front     where the neck begins
 * @param knee      where it begins to go down
 * @param foot      where it is down
 * @param joint     where the deep beam begins, a plate across between
 * @param strapFrom where the strap under it begins
 * @param strapTo   where that ends, under the deep beam
 * @param strapWide how wide the strap is
 * @param corner    how far back over the deep beam the plate that stiffens the step reaches
 * @param cornerUp  how far up from that
 */
public record Gooseneck(double front, double knee, double foot, double joint, double strapFrom, double strapTo,
                        double strapWide, double corner, double cornerUp) {

    public Gooseneck {
        if (!(front > strapFrom && strapFrom > knee && knee > foot && foot > joint && joint > strapTo)) {
            throw new IllegalArgumentException("a gooseneck's places from the front back");
        }
    }
}
