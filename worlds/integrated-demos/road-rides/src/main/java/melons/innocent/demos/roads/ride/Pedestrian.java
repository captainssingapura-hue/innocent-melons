package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The figure in a run of several, on foot or on its jets as the map's own walk has it: its flight, which walks where
 * its walk engines take it onto its feet, and those engines, by which it is set down where it gets out.
 *
 * @param flown   how it goes
 * @param engines what walks it
 */
record Pedestrian(Flown flown, Engines engines) {

    /** Where its feet are at its last step. */
    Vec3 feet() {
        return flown.shown(1).feet();
    }

    /** Set down at {@code feet}, turned {@code yaw} degrees, from its next step: dropped there onto its feet. */
    void setDown(final Vec3 feet, final double yaw) {
        engines.sent(feet, yaw);
    }
}
