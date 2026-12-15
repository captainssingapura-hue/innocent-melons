package melons.innocent.testkit.curved;

import com.example.fxsuite.vulkan.onfoot.ByTheCore;
import com.example.fxsuite.vulkan.onfoot.OnThings;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.Stepping;
import melons.innocent.testkit.TestKit;

import java.io.IOException;

/**
 * The trial of tops that are not level, walked on a test ground: a mound to walk over, a boulder to jump onto, and
 * two slopes on posts to walk up, one gentle and one steep. The walk's window says what is underfoot, how the
 * surface differs between the two feet and how it differs a metre ahead.
 *
 * <p>Its figure goes by the core, among things of regular shapes as the core has them: each is met as the shape
 * it is, and the surface on top of it is worked out from that shape when something walks on it.
 */
public final class CurvedWalk {

    /** How far over its feet a walk says its figure's head is. */
    private static final double EYES = 160;

    private CurvedWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Curves curves = new Curves();
        final Treading treading = new Treading(curves);
        new TestKit("Simple shapes whose tops are not level: a mound, a boulder and two slopes", new BaseMap())
                .with((card, laid) -> new CurvedPlace(card, laid, curves, treading))
                .walked(new Stepping(new ByTheCore(
                        () -> new OnThings(curves.world().core(), curves.world().state(), curves)), (step, going) -> {
                            final Vec3 head = going.head(1);
                            treading.stepped(new Spot(head.x(), head.y() - EYES, head.z()), going.yaw(1));
                        }));
    }
}
