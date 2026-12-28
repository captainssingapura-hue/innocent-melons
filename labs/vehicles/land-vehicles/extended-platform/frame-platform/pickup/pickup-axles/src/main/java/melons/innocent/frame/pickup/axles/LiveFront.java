package melons.innocent.frame.pickup.axles;

import melons.innocent.extended.corner.Hub;
import melons.innocent.frame.axles.AxleDrive;
import melons.innocent.frame.axles.DamperSize;
import melons.innocent.frame.axles.Housing;
import melons.innocent.vehiclelab.wheels.WheelSize;

/**
 * How big a live front axle on coils is, all of it.
 *
 * @param ends    what is at its ends
 * @param housing its housing; its coils stand on what are its springs' pads
 * @param aside   how far to the left its case is, clear of the engine
 * @param drive   what drives its wheels
 * @param swivel  what its wheels are turned about
 * @param coil    its coils
 * @param damper  its dampers
 * @param foot    how far out its dampers' feet are
 * @param under   how far under the axle's middle they are
 * @param arm     its radius arms
 * @param rod     its Panhard rod
 * @param linkage what steers it
 * @param bar     its anti-roll bar
 * @param free    how far up it goes before it meets its stops
 * @param stop    how far round those are
 */
record LiveFront(WheelEndSize ends, Housing housing, double aside, AxleDrive drive, Swivel swivel, CoilSize coil,
                 DamperSize damper, double foot, double under, ArmSize arm, RodSize rod, Linkage linkage,
                 BarOnAxle bar, double free, double stop) {

    /**
     * The heavy pickup's. Published or listed for one: its track, its tyres, its discs, its crown wheel, its tubes, how
     * long its dampers are shut and about how long its Panhard rod is; and how thick one bar sold for it is, 1 1/8
     * inch. Its wheels are bolted as far out as a replica of the factory's is, 40 mm. The rest is chosen.
     */
    LiveFront() {
        this(new WheelEndSize(173.5, new WheelSize(245, 75, 17), new VentedBrake(18.15, 3.85, 5, 1,
                        new DiscHat(12.2, 10.8, 10.1, 13.6)), new Hub(10, 8, 17, 4.5,
                        new AxleDrive().lock().bore()), 6.5, 15.6, 10, 9, 4, 7.8),
                new Housing(14.5, 9, 15, 4, 32, 4.7625, 1.27, 6, 5.8, 9, 9, 7.6, 7.5), 26,
                new AxleDrive(), new Swivel(9.5, 16.75, 14.25, 0.6, 1.4, 6.5, 1.9), new CoilSize(6.2, 0.9, 9, 7.1, 5),
                new DamperSize(2.77, 0.9, 2.2, 6.6, 0.8, 40), 57, 0.2,
                new ArmSize(45, 9, 8.6, 2.8, 6.4, 3.6, 5.2), new RodSize(47, 4.3, 1.5, 2.5, 4),
                new Linkage(13.2, 7.6, 24.5, 22.5, 4.7, 33, 5.5, 31.9, 16.1, 1.7, 1.5),
                new BarOnAxle(new BarSize(1.43, 1.43, 5, 3.3, 0.65, 1.7, 2.4, 0.7), 36.8, 13.8, 15, 7.3, 2.6, 5), 9,
                3.2);
    }
}
