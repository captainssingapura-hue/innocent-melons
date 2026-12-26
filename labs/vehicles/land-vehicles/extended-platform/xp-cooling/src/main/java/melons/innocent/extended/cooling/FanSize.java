package melons.innocent.extended.cooling;

/**
 * How big a fan that an engine turns is, and its clutch, in centimetres: how far along is ahead, in the engine's frame.
 *
 * @param clutch what it is on
 * @param middle where the middle of its blades is
 * @param tip    how far out those reach
 * @param hub    how far round its hub is
 * @param wall   how thick that is
 * @param blades how many blades it has
 * @param tipped how far those are tipped, in degrees
 * @param root   how wide a blade is at the hub, either way from its middle
 * @param end    and at its tip
 */
public record FanSize(Clutch clutch, double middle, double tip, double hub, double wall, int blades, double tipped,
                      double root, double end) {

    /**
     * The clutch.
     *
     * @param on     where on what turns it is said to be bolted
     * @param from   where it begins, clear of that one's nut
     * @param body   where its body begins
     * @param face   where that ends, the fan on it
     * @param neck   how far round it is up to its body
     * @param round  how far round its body is
     * @param ribs   how far round the ribs are that cool it
     * @param ribbed how many of them there are
     */
    public record Clutch(double on, double from, double body, double face, double neck, double round, double ribs,
                         int ribbed) {
    }
}
