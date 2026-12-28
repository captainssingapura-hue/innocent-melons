package melons.innocent.frame.pickup.axles;

import melons.innocent.extended.corner.Hub;
import melons.innocent.vehiclelab.wheels.WheelSize;

/**
 * How big what is at a rear axle's ends is, in centimetres.
 *
 * @param track   how far apart its wheels are, middle to middle
 * @param tyre    its tyres' size
 * @param brake   its brakes
 * @param hub     its hubs, and the studs its wheels are bolted on by
 * @param deep    how far in from the wheel's middle its hubs turn
 * @param caliper how far ahead of the wheel's middle its calipers are bolted
 * @param centre  how far round its wheels' centres are, the studs within
 * @param ring    how far round the rings its hubs turn in are
 * @param face    how far out of the wheel's middle its hubs' faces are, which its wheels are bolted to
 * @param spokes  how far out of it its wheels' spokes are, clear of its calipers
 */
record WheelEndSize(double track, WheelSize tyre, VentedBrake brake, Hub hub, double deep, double caliper,
                    double centre, double ring, double face, double spokes) {

    /** The light pickup's: as wide as the off-road one its figures are after, on its tyres, with its discs. */
    WheelEndSize() {
        this(187, new WheelSize(315, 70, 17), new VentedBrake(16.8, 2, 4.5), new Hub(7.8, 6, 13.5, 4), 8, 14.5, 8,
                7.5, -1, 5);
    }
}
