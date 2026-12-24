package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

/**
 * Whether whoever looks can see nothing of what is within {@code reach} of a spot, over the ground: it is far aside of
 * the way they look, or behind them. Never said of what is close by, nor to who looks steeply up or down.
 */
record Unseen(Camera camera) {

    /** The cosine of how far aside the widest picture shows anything, and how level a look has to be. */
    private static final double ASIDE = 0.55;
    private static final double LEVEL = 0.8;

    boolean of(final Vec3 spot, final double reach) {
        final double level = Math.hypot(camera.ahead().x(), camera.ahead().z());
        final double x = spot.x() - camera.eye().x() + 2 * reach * camera.ahead().x();
        final double z = spot.z() - camera.eye().z() + 2 * reach * camera.ahead().z();
        return level > LEVEL && (x * camera.ahead().x() + z * camera.ahead().z()) / level < ASIDE * Math.hypot(x,
                z);
    }
}
