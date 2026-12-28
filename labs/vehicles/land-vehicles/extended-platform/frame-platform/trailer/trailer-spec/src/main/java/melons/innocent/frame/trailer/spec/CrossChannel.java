package melons.innocent.frame.trailer.spec;

/**
 * A crossmember of one channel, welded between two beams' webs: its web upright and ahead, its two flanges back from
 * that. In centimetres.
 *
 * @param name   what it is called
 * @param along  where its web's front is along the frame
 * @param top    how high its top is over the ground
 * @param high   how high it is
 * @param flange how wide its flanges are
 */
public record CrossChannel(String name, double along, double top, double high, double flange) {

    public CrossChannel {
        if (high <= 0 || flange <= 0) {
            throw new IllegalArgumentException(name + ": some height, and some flanges");
        }
    }

    /** How high its bottom is over the ground. */
    public double bottom() {
        return top - high;
    }

    /** Where its flanges end along the frame. */
    public double behind() {
        return along - flange;
    }
}
