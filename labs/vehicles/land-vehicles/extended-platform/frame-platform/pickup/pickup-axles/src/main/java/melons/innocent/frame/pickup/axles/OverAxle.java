package melons.innocent.frame.pickup.axles;

import melons.innocent.frame.pickup.spec.LeafMounts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Station;

/**
 * What a frame has over a live axle, on the right: what its springs and its dampers are held by, and the rail there.
 *
 * @param mounts  what holds them, and where along the frame the axle is
 * @param across  the rail's inner and outer sides over the axle
 * @param upright its bottom and its top there
 */
record OverAxle(LeafMounts mounts, Station across, Station upright) {

    /** What {@code frame} has; refused if that is made for another kind of axle. */
    OverAxle(final PickupFrame frame) {
        this(frame.rearSuspension().leaves(), frame.across().at(-frame.wheelbase()),
                frame.upright().at(-frame.wheelbase()));
    }
}
