package melons.innocent.extended.driveline;

/**
 * How big a transfer case is, in centimetres; along it, from where it is bolted to the gearbox.
 *
 * @param bolted     how far round what it is bolted to the gearbox by is
 * @param left       how far to the left of its rear output its front one is
 * @param down       how far under it that is
 * @param from       where the case its chain runs in begins
 * @param to         where that ends
 * @param main       how far round about the main shaft that is
 * @param round      how far round about the front output it is
 * @param rear       where its rear flange's face is
 * @param front      where its front one's is
 * @param rearPlate  how far round the rear flange is
 * @param frontPlate how far round the front one is
 * @param shaft      how far round its shafts are
 */
public record CaseSize(double bolted, double left, double down, double from, double to, double main, double round,
                       double rear, double front, double rearPlate, double frontPlate, double shaft) {

    /** A light pickup's, every size chosen. */
    public CaseSize() {
        this(10.5, 20.5, 15.5, 14, 23, 11.5, 8.5, 37, 3, 4.8, 4.8, 2);
    }

    /** How far apart its two outputs are, as its chain is made for. */
    public double apart() {
        return Math.hypot(left, down);
    }
}
