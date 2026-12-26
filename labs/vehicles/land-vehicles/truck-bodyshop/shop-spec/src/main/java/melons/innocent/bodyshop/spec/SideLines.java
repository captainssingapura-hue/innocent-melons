package melons.innocent.bodyshop.spec;

/**
 * Where a side frame's bars run, their middle lines, in centimetres; the right one's. Along and up they follow the
 * reference's side drawing: the door's edges, the windscreen's edge, the roof's. How far out they are is estimated.
 *
 * @param sillOut   how far out the sill is
 * @param sillFront how far ahead it ends
 * @param out       how far out the posts are, up to the belt
 * @param belt      how high that is: the foot of the windscreen
 * @param hinge     how far along the hinge post is
 * @param lock      how far along the lock post is
 * @param back      how far along the back post is
 * @param foot      how far along the windscreen pillar's foot is
 * @param head      where its head is, and the roof rail from there back
 */
public record SideLines(double sillOut, double sillFront, double out, double belt, double hinge, double lock,
                        double back, double foot, Place head) {

    /** The day cab's. */
    SideLines() {
        this(98, 150, 97.5, 88, 143, 15, 4, 142.5, new Place(91, 167, 105.5));
    }
}
