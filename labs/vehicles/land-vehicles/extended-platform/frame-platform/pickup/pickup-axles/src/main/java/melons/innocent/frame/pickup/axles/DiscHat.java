package melons.innocent.frame.pickup.axles;

/**
 * How a brake disc's middle is, in centimetres, all from the axle: big enough for the hub that goes in it.
 *
 * @param ring   how far in the rings the pads grip reach
 * @param round  how far round its hat is, inside
 * @param flange how far round the hole in its face is, the hub's flange in it
 * @param cheek  how far in the caliper's cheeks reach
 */
record DiscHat(double ring, double round, double flange, double cheek) {

    /** The light pickup's. */
    DiscHat() {
        this(10, 8.6, 7.9, 12.2);
    }
}
