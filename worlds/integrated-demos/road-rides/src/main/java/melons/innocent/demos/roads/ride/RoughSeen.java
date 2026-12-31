package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.view.Camera;

import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.bench.PlatformDrawn;
import melons.innocent.parts.core.PartAt;

import java.util.function.Function;

/**
 * A car off the road on the card, drawn as it is on the road but for where it has been taken: its body as it is
 * turned, and each of its wheels as high as its own spring has it ({@link RoughPlacing}).
 *
 * @param placing where it is drawn
 * @param drawn   it on the card
 */
record RoughSeen(RoughPlacing placing, PlatformDrawn drawn) implements AutoCloseable {

    /** {@code car} put on {@code card}. */
    RoughSeen(final OnItsWheels car, final Card card, final Laid laid) {
        this(new RoughPlacing(car.wheels()), new PlatformDrawn(card, laid, car.built()));
    }

    /** What of it is not seen through by {@code pass} as {@code camera} sees it, seen in {@code shown}, as {@code it}
     * has it. */
    void drawn(final Pass pass, final Camera camera, final RoughShown it, final OnShow shown) {
        drawn.drawn(pass, camera, shown, placing.carried(it), placing.parts(it));
    }

    /** What of it is seen through, after all that is not. */
    void seenThrough(final Pass pass, final Camera camera, final RoughShown it, final OnShow shown) {
        drawn.seenThrough(pass, camera, shown, placing.carried(it), placing.parts(it));
    }

    @Override
    public void close() {
        drawn.close();
    }
}
