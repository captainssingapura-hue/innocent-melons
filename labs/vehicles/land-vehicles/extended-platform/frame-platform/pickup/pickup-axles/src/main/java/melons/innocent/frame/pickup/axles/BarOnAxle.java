package melons.innocent.frame.pickup.axles;



/**
 * Where an anti-roll bar turns on a live front axle, and how big it is: across behind the axle and under its case, its
 * arms going back. In centimetres, from the axle's middle.
 *
 * @param size   how big it is
 * @param out    how far out its rubbers are
 * @param under  how far under the axle's middle it is
 * @param behind how far behind it
 * @param ends   how far under the axle's middle its arms' ends are, standing
 * @param rubber how far round its rubbers are
 * @param wide   how wide the brackets round them are
 */
record BarOnAxle(BarSize size, double out, double under, double behind, double ends, double rubber, double wide) {
}
