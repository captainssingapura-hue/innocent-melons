package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What is in sight of a camera, kept from sweep to sweep: a block that returned a ray stays in sight for a while
 * after, so what falls between two rays one sweep and is met the next does not come and go. A sweep is made every
 * few pictures, not every one.
 */
final class Sighted {

    /** How many pictures apart sweeps are made. */
    private static final int EVERY = 4;
    /** How many sweeps a block stays in sight after it last returned a ray. */
    private static final int KEPT = 45;

    private final Lidar lidar;
    private final Lidar.Fan fan = new Lidar.Fan(48, 27, 2.4, 0.02, 1);
    private final Map<String, Long> last = new HashMap<>();
    private long pictures;
    private long sweeps;
    private double took;
    private long met;

    Sighted(final List<Passing> blocks) {
        this.lidar = new Lidar(blocks);
    }

    private Spot spot(final Vec3 one) {
        return new Spot(one.x(), one.y(), one.z());
    }

    /** Told of each picture's camera. */
    void looked(final Camera camera) {
        if (pictures++ % EVERY != 0) {
            return;
        }
        final long began = System.nanoTime();
        final Lidar.Returned returned = lidar.swept(spot(camera.eye()), spot(camera.right()), spot(camera.up()),
                spot(camera.ahead()), camera.fieldOfView(), fan, sweeps);
        for (int block = 0; block < returned.strength().length; block++) {
            if (returned.strength()[block] > 0) {
                last.put(lidar.blocks().get(block).name(), sweeps);
            }
        }
        sweeps++;
        met = returned.met();
        took = 0.9 * took + 0.1 * (System.nanoTime() - began) / 1e6;
    }

    /** Whether a block is in sight. */
    boolean sees(final String name) {
        final Long at = last.get(name);
        return at != null && sweeps - at <= KEPT;
    }

    String said() {
        final long seen = lidar.blocks().stream().filter(one -> sees(one.name())).count();
        return String.format("rays: %d a sweep, a sweep every %d pictures taking %.2f ms; %d returns the last sweep;"
                + " %d of %d blocks in sight", fan.across() * fan.up(), EVERY, took, met, seen, lidar.blocks().size());
    }
}
