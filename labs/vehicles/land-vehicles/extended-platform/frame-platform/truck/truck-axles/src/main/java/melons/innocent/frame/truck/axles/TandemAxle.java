package melons.innocent.frame.truck.axles;

import melons.innocent.frame.axles.AxleDrive;
import melons.innocent.frame.axles.DamperSize;
import melons.innocent.frame.axles.FullFloat;
import melons.innocent.frame.axles.Housing;
import melons.innocent.frame.axles.RibTyre;
import melons.innocent.frame.axles.TruckHub;
import melons.innocent.vehiclelab.wheels.WheelSize;

/**
 * How big one of a truck's driven rear axles is, all of it but what its frame says. In centimetres.
 *
 * @param track   how far apart the middles of its twin wheels are
 * @param tyre    its tyres' size
 * @param ribs    their tread and walls
 * @param rim     how thick its wheels' discs are
 * @param housing what is round its gears
 * @param gears   those
 * @param shaft   the shafts from them to its wheels
 * @param box     its housing's arms
 * @param hub     its hubs
 * @param brake   its brakes
 * @param disc    how far in from the inner wheel's middle its brake's disc is
 * @param leaf    its springs' leaves
 * @param air     its air springs
 * @param damper  its dampers
 * @param foot    how far ahead of the axle's line their feet are
 * @param rod     how far out the rod across is hinged on the axle
 * @param through how far over the pinion's line, tipped as that is, the shaft through the first axle is
 * @param up      how far up it goes
 * @param down    how far down
 */
record TandemAxle(double track, WheelSize tyre, RibTyre ribs, double rim, Housing housing, AxleDrive.Gears gears,
                  Shaft shaft, Box box, DriveHub hub, AirBrake brake, double disc, TrailingLeaf leaf, AirBag air,
                  DamperSize damper, double foot, double rod, double through, double up, double down) {

    /**
     * A shaft: how far {@code round} it is, how far out of the gears' middle it begins, and the flange it ends in.
     */
    record Shaft(double round, double inner, FullFloat.Flanged flange) {
    }

    /**
     * The arms of its housing, square and hollow: how far their sides are from the axle's line, how thick those are,
     * how far out they widen toward the gears and how high they are there, and how far out they end.
     */
    record Box(double half, double wall, double from, double tall, double end) {
    }

    /**
     * The first axle's of the long-bonneted tractor's pair, or the second's. Published or listed for one: how its twins
     * stand apart, its tyres, its crown wheel, its ratio of 2.41, its shafts, how far its pinion is tipped up, how
     * thick its housing's walls are, how wide its leaves are, its discs. Its track is an estimate. The rest is chosen.
     */
    TandemAxle(final boolean first) {
        this(184, new WheelSize(295, 75, 22.5), new RibTyre(new WheelSize(295, 75, 22.5), 10.4, 11.5, 4, 1.1, 1.9), 2,
                new Housing(22, 13.4, 0, 4, first ? 36 : 40, 4, 1.1, 0, 0, 0, 0, 0, first ? 2.38 : 10.88),
                new AxleDrive.Gears(19.5, 13.2, 41, 17, 8.1, 5.5, 3.4),
                new Shaft(2.665, 2.7, new FullFloat.Flanged(10.2, 2, 8, 8.6, 1.4, 1.2)),
                new Box(6.5, 1.1, 30, 14, 62.3),
                new DriveHub(new TruckHub(14.757, 16.8, 10, 28.575, 10.9, 6, 8.7, 4, 4), 6.6, 7.6, 5, 4.2, 2.95),
                new AirBrake(21.5, 4.5, 13.2, 3, 10.2, 4, 2.6, 199, 26, 8.3, 22), 3.5, new TrailingLeaf(),
                new AirBag(), new DamperSize(3.3, 1.1, 2.4, 4.8, 1, 29.5), 12, 25, -13.2, 7.2, 8);
    }

    /** How far apart the middles of the two wheels at each end are. */
    double twins() {
        return 2 * (hub.by().face() + rim);
    }

    /** How far out the hub ends, from the inner wheel's middle, and the shaft's flange is bolted on. */
    double end() {
        return hub.end();
    }
}
