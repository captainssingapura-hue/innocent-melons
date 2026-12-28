package melons.innocent.frame.axles;

import melons.innocent.extended.corner.Hub;

/**
 * How big what drives the wheels of a full floating live axle is: its gears, and shafts that only turn the wheels, the
 * hubs carrying all the load. Each is slid in through its hub and bolted on the hub's face by a flange of its own. In
 * centimetres.
 *
 * @param gears  its gears
 * @param round  how far round its shafts are
 * @param inner  how far from the gears' middle those begin
 * @param bore   the hubs' holes, wider at the face for the shafts' to widen into their flanges
 * @param flange those
 * @param wheel  how far round the hole in a wheel's centre they stand in is
 */
public record FullFloat(AxleDrive.Gears gears, double round, double inner, Hub.Bore bore, Flanged flange,
                        double wheel) {

    /**
     * A shaft's flange.
     *
     * @param round  how far round it is
     * @param thick  how thick it is
     * @param bolts  how many hold it
     * @param circle how far from the shaft's middle those are
     * @param head   how far round their heads are
     * @param high   how far those stand out
     */
    public record Flanged(double round, double thick, int bolts, double circle, double head, double high) {
    }

    /**
     * The heavy pickup's. Listed for one: its crown wheel, 10 1/2 inches across; its pinion's shaft, 1.939; its shafts,
     * 1 1/2 inches across with 35 splines; its gears' 3.73. The rest is chosen.
     */
    public FullFloat() {
        this(new AxleDrive.Gears(13.335, 9.05, 41, 11, 4.25, 2.8, 2.46), 1.905, 1.7, new Hub.Bore(2.1, 3, 1.2),
                new Flanged(5.6, 1.3, 8, 4.4, 0.8, 0.9), 6.2);
    }
}
