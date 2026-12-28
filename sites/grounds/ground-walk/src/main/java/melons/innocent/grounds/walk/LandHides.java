package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.visibility.LandLidar;

import java.util.List;
import java.util.Optional;

/**
 * What a land hides of whatever is drawn after it, and of itself, told to each picture as the land is drawn: rays are
 * fired all round from the eye, and what none reaches for solid land is behind it. Land nearer than half a kilometre
 * stops none; a run may say another distance, {@code -Dland.hides.from=<metres>}, or {@code none} for nothing hidden,
 * for telling whether anything is missed.
 */
final class LandHides implements AutoCloseable {

    /** Metres. */
    private static final String FROM = "500";

    private final Optional<LandLidar> lidar = Optional.of(System.getProperty("land.hides.from", FROM)).filter(
            said -> !"none".equals(said)).map(said -> new LandLidar(100 * Double.parseDouble(said)));

    /** Tells {@code pass}, where it draws what {@code camera} sees, what is hidden by {@code land}, drawn whole. */
    void told(final Pass pass, final Camera camera, final List<Block> land) {
        if (lidar.isEmpty() || pass.aspect().isEmpty()) {
            return;
        }
        lidar.get().from(spot(camera.eye()), land.stream().flatMap(block -> block.solid().stream()).toList())
                .ifPresent(rays -> pass.hiding((least, most) -> rays.behind(new Bounds(spot(least), spot(most)))));
    }

    private Spot spot(final Vec3 at) {
        return new Spot(at.x(), at.y(), at.z());
    }

    @Override
    public void close() {
        lidar.ifPresent(LandLidar::close);
    }
}
