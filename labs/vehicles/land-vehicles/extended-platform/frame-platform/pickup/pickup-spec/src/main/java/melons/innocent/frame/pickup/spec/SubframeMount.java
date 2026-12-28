package melons.innocent.frame.pickup.spec;

/**
 * Where a rear subframe is bolted up to a rail, under it: a round boss from the rail down to the subframe's sleeve, and
 * a bolt down through that to a washer. In centimetres, on the right.
 *
 * @param name   what it is called
 * @param along  where it is along the frame, ahead of the front axle
 * @param out    how far out it is
 * @param up     how high the middle of the subframe's sleeve is over the ground
 * @param sleeve how long that sleeve is
 * @param round  how round the boss is
 * @param bolt   how round the bolt is
 */
public record SubframeMount(String name, double along, double out, double up, double sleeve, double round,
                            double bolt) {

    public SubframeMount {
        if (bolt >= round || sleeve <= 0) {
            throw new IllegalArgumentException(name + ": a bolt inside its boss, and a sleeve to go through");
        }
    }

    /** How high the sleeve's top is. */
    public double top() {
        return up + sleeve / 2;
    }
}
