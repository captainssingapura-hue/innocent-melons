package melons.innocent.frame.trailer.spec;

/**
 * The bar across a container trailer's end that a container's corners sit on or against, and are locked to: a trough
 * of sheet right across, wider than the frame. In centimetres.
 *
 * @param name   what it is called
 * @param front  where its front is along the frame
 * @param back   where its back is
 * @param bottom how high its bottom is over the ground
 * @param top    how high its top is
 * @param half   how far out it reaches
 * @param locks  how far out its locks are, as a container's corner castings are
 * @param lockUp how high the middle of a lock through its back is; of one that stands on it, its foot
 * @param low    how high its back is, where that is lower
 * @param cut    how much is cut off its front corners, at 45 degrees
 */
public record ContainerBolster(String name, double front, double back, double bottom, double top, double half,
                               double locks, double lockUp, double low, double cut) {
    /** What the two are called. */
    public static final String FRONT = "front bolster";
    public static final String REAR = "rear bolster";

    public ContainerBolster {
        if (front <= back || top <= bottom || locks >= half) {
            throw new IllegalArgumentException(name + ": some size, and its locks within its ends");
        }
    }

    /** Where its middle is along the frame. */
    public double middle() {
        return (front + back) / 2;
    }
}
