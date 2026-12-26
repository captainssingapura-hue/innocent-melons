package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.glm.bench.PlatformDrawn;

/**
 * The GLM car on the card, drawn as its bench draws it, carried where the road's car has it ({@link CarPlacing}): its
 * solid parts, then its glass.
 *
 * @param car     the car
 * @param placing where it is drawn
 * @param drawn   it on the card
 */
record CarSeen(GlmCar car, CarPlacing placing, PlatformDrawn drawn) implements AutoCloseable {

    /** {@code car} put on {@code card}. */
    CarSeen(final GlmCar car, final Card card, final Laid laid) {
        this(car, new CarPlacing(car), new PlatformDrawn(card, laid, car.built()));
    }

    /** It by {@code pass} as {@code camera} sees it, as {@code it} has it. */
    void drawn(final Pass pass, final Camera camera, final CarShown it) {
        drawn.drawn(pass, camera, car.shown(), placing.carried(it), part -> placing.moved(part, it));
        drawn.seenThrough(pass, camera, car.shown(), placing.carried(it), part -> placing.moved(part, it));
    }

    @Override
    public void close() {
        drawn.close();
    }
}
