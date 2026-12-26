package melons.innocent.figures.posed;

/**
 * What a figure stands in, as far as where its feet meet the ground goes: how far under the skin of its heel the
 * ground is, and how far under the ball of its foot, in centimetres of the body as it is made. A boot with a heel
 * stands the heel off the ground further than the ball, so a figure in such boots stands with its foot tipped a
 * little toes down to have both on the ground.
 *
 * @param heel  how far under the skin of the heel the ground is
 * @param tread how far under the skin of the ball of the foot
 */
public record Footwear(double heel, double tread) {

    /** Bare feet: the skin on the ground. */
    public Footwear() {
        this(0, 0);
    }
}
