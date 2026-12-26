package melons.innocent.frame.spec;

/**
 * Two edges of a rail at one place along the frame: its inner and its outer side, seen from above, out from the frame's
 * middle; or its bottom and its top, seen from the side. In centimetres.
 *
 * @param along where along the frame, ahead of the front axle; behind it less than nought
 * @param near  the edge nearer nought: the inner side, or the bottom
 * @param far   the other: the outer side, or the top
 */
public record Station(double along, double near, double far) {

    public Station {
        if (far <= near) {
            throw new IllegalArgumentException("a rail has some width at " + along + ": " + near + " to " + far);
        }
    }

    /** How far it is between its two edges. */
    public double wide() {
        return far - near;
    }

    /** Halfway between them. */
    public double middle() {
        return (near + far) / 2;
    }
}
