package melons.innocent.core.collision;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;

/**
 * Where a thing going its way first touches another: decided once, for both.
 *
 * @param what  the solid it touches
 * @param share how much of its way it has gone
 * @param spot  where on it, in the world, the two touch
 * @param out   which way is out of the solid there, one long
 */
public record Contact(Path what, double share, Spot spot, Spot out) {
}
