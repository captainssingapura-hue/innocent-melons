package melons.innocent.frame.truck.axles;

import melons.innocent.frame.axles.DamperSize;
import melons.innocent.frame.axles.Held;
import melons.innocent.frame.axles.RibTyre;
import melons.innocent.frame.axles.TruckHub;
import melons.innocent.vehiclelab.wheels.WheelSize;

/**
 * How big a truck's front axle is, all of it.
 *
 * @param track  how far apart its wheels are, middle to middle
 * @param tyre   its tyres' size
 * @param ribs   their tread and walls
 * @param pins   what its wheels are turned about
 * @param beam   its beam
 * @param hub    its hubs, the spindles in them and what its wheels are bolted on by
 * @param brake  its brakes
 * @param disc   how far in from the wheel's middle its brake's disc is
 * @param spring its springs, before it is known how far ahead they reach
 * @param held   what holds those
 * @param damper its dampers
 * @param foot   how far behind the axle's line its dampers' feet are, and how far under the wheels' middles
 * @param rods   what steers it
 * @param free   how far up it goes before it meets its stops
 */
record SteerAxle(double track, WheelSize tyre, RibTyre ribs, KingPins pins, BeamSize beam, TruckHub hub, AirBrake brake,
                 double disc, TaperLeaf spring, Held held, DamperSize damper, Foot foot, SteerRods rods, double free) {

    /** Where a damper's foot is: how far {@code behind} the axle's line, and {@code under} its wheels' middles. */
    record Foot(double behind, double under) {
    }

    /**
     * The long-bonneted tractor's. Published or listed for one: its tyres; its pins, how far round they are and where
     * their lines meet the ground; how far its beam drops; the studs, the circle they stand on, the pilot and how far
     * out the wheel is bolted; its discs; and its springs, how long, how wide, of how many leaves and how thick
     * together. How far apart its wheels are is an estimate. The rest is chosen.
     */
    SteerAxle() {
        this(207, new WheelSize(295, 75, 22.5), new RibTyre(new WheelSize(295, 75, 22.5), 10.4, 11.5, 4, 1.1, 1.5),
                new KingPins(90.805, 6.25, 3.5, 2.25, 5.8, 10, 0.15, 1.6, 5.2),
                new BeamSize(9.6, 10, 11, 2.2, 2.4, 2.6, 8.5),
                new TruckHub(14.76, 16.8, 10, 28.575, 10.9, 6, 8.7, 4, 2),
                new AirBrake(21.5, 4.5, 13.2, 3, 10.2, 4, 2.6, 140, 26, 8.3, 13), 3.5,
                new TaperLeaf(10.16, 1.7, 1.2, 8, 3.2, 1.25, 0, 76.2),
                new Held(0.95, 6.8, 1.5, 1.5, 1, 3.2, 3, 1.2), new DamperSize(3.3, 1.1, 2.4, 4.8, 1, 38),
                new Foot(13, 12.2), new SteerRods(53, 22, 22, 7.2, 19.5, 2.83, 19.2, 2, 1.7, 35, 40), 9.5);
    }
}
