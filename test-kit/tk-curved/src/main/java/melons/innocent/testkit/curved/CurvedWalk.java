package melons.innocent.testkit.curved;

import com.example.fxsuite.vulkan.bench.Afoot;
import com.example.fxsuite.vulkan.onfoot.ByTheCore;
import com.example.fxsuite.vulkan.onfoot.Chosen;
import com.example.fxsuite.vulkan.onfoot.OnThings;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.Stepping;
import melons.innocent.testkit.TestKit;

import java.io.IOException;

/**
 * The trial of curved surfaces, walked on a test ground: a spiral ramp to walk up, a vault to walk under and over,
 * and a dome to walk over. The walk's window says what is underfoot, how the surface differs between the two feet
 * and how it differs a metre ahead.
 *
 * <p>Its figure goes by the core unless the run says otherwise: the core's walker among the three shells as the
 * core has them, each an object with room whose top is a surface. {@code -Dbench.avatar=old} brings back the old
 * engine's avatar, which goes over the engine's own pavements and stands with each foot on its own ground.
 */
public final class CurvedWalk {

    /** How far over its feet a walk says its figure's head is. */
    private static final double EYES = 160;

    private CurvedWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Curves curves = new Curves();
        final Treading treading = new Treading(curves);
        new TestKit("Curved surfaces: a spiral ramp, a vault and a dome", new BaseMap())
                .with((card, laid) -> new CurvedPlace(card, laid, curves, treading))
                .walked(new Stepping(new Chosen("core").old() ? new Afoot() : new ByTheCore(
                        () -> new OnThings(curves.world().core(), curves.world().state(), curves)), (step, going) -> {
                            final Vec3 head = going.head(1);
                            treading.stepped(new Spot(head.x(), head.y() - EYES, head.z()), going.yaw(1));
                        }));
    }
}
