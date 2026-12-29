package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.view.Camera;
import java.util.function.Function;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.bench.PlatformDrawn;
import melons.innocent.parts.core.PartAt;

/**
 * A car off the road on the card, drawn as it is on the road but for where it has been taken: its body as it is
 * turned, and each of its wheels as high as its own spring has it ({@link RoughPlacing}).
 *
 * @param car     the car
 * @param placing where it is drawn
 * @param drawn   it on the card
 */
record RoughSeen(Driveable car, RoughPlacing placing, PlatformDrawn drawn) implements AutoCloseable {

    /** {@code car} put on {@code card}. */
    RoughSeen(final Driveable car, final Card card, final Laid laid) {
        this(car, new RoughPlacing(car, car.wheels()), new PlatformDrawn(card, laid, car.built()));
    }

    /** It by {@code pass} as {@code camera} sees it, from its driver's seat or not, as {@code it} has it. */
    void drawn(final Pass pass, final Camera camera, final RoughShown it, final boolean seated) {
        final OnShow shown = seated ? car.within() : car.shown();
        final Mat4 carried = placing.carried(it);
        final Function<PartAt, Mat4> parts = placing.parts(it);
        drawn.drawn(pass, camera, shown, carried, parts);
        drawn.seenThrough(pass, camera, shown, carried, parts);
    }

    @Override
    public void close() {
        drawn.close();
    }
}
