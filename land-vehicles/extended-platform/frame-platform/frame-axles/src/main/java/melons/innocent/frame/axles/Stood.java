package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.wheels.WheelSize;

/**
 * Where a right wheel stands, and on which tyre.
 *
 * @param name   which axle's it is
 * @param middle its middle, over the ground by its tyre
 * @param size   its tyre
 */
public record Stood(String name, Vec3 middle, WheelSize size) {
}
