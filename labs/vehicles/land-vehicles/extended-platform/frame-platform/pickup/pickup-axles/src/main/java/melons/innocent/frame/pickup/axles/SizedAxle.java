package melons.innocent.frame.pickup.axles;

import melons.innocent.extended.corner.Hub;
import melons.innocent.frame.axles.DamperSize;
import melons.innocent.frame.axles.FullFloat;
import melons.innocent.frame.axles.Held;
import melons.innocent.frame.axles.Housing;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.Optional;

/**
 * The live axle on leaf springs that goes under a frame of each size. The parts are the same; only their figures
 * differ.
 *
 * <p>Of the heavy one's, read off published drawings or listed for a three-quarter-ton pickup: its track and tyres;
 * its springs' leaves, their width, their length behind and how thick the pack is; its discs; its case's crown wheel,
 * its tubes and its U-bolts; how long its dampers are shut; and how far out its wheels are bolted, a replica of the
 * factory's being listed at 40 mm. The rest is chosen.
 *
 * @param size the frame's size
 */
record SizedAxle(FrameSize size) {

    /** Its figures. */
    LeafAxle leaf() {
        return switch (size) {
            case LIGHT -> new LeafAxle();
            case HEAVY -> heavy();
        };
    }

    private LeafAxle heavy() {
        final FullFloat drive = new FullFloat();
        return new LeafAxle(new WheelEndSize(170.6, new WheelSize(245, 75, 17), new VentedBrake(18.15, 3.8, 5, 1,
                new DiscHat(12.2, 10.8, 10.1, 13.6)), new Hub(10, 8, 17, 4.5, drive.bore()), 4.5, 15.6, 10, 9,
                4, 7.8),
                new Housing(15.5, 9.5, 18, 4.4, 36, 4.445, 1, 7.4, 5.1, 16, 7.6, 5.4, 3), Optional.of(drive),
                new LeafSpring(7.62, 1.3, 3, 2.77, 8, 3, 0.95, 0, 84.3),
                new Held(0.79, 5.5, 1.3, 1.45, 0.8, 2.5, 2.2, 0.9),
                new DamperSize(2.77, 1, 2.2, 4.8, 0.8, 46.4), 6.5, -10, 9, 3.8);
    }
}
