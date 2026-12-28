package melons.innocent.frame.axles;

/**
 * How big what holds a leaf spring is, in centimetres: the U-bolts that clamp it to the axle, their plate and nuts; and
 * the shackle it swings on.
 *
 * @param wire  how far round the U-bolts' wire is
 * @param apart how far ahead of the axle's middle and behind it they are
 * @param plate how thick the plate under the axle is
 * @param nut   how far round their nuts are
 * @param cheek how thick the shackle's plates are
 * @param end   how far round their ends are
 * @param bush  how far round the bush it hangs by is
 * @param bolt  how far round its bolts are
 */
public record Held(double wire, double apart, double plate, double nut, double cheek, double end, double bush,
                   double bolt) {

    /** The light pickup's, chosen. */
    public Held() {
        this(0.7, 5.1, 1, 1.25, 0.6, 2.2, 2, 0.75);
    }
}
