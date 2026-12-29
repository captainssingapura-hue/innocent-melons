package melons.innocent.demos.roads.ride;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Frame;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.WorksPlace;

/**
 * A car moved by the off-road engine over all that a base comes to, wherever it is set down.
 *
 * @param base the base
 * @param car  the car
 * @param told what is told of the car each step
 */
record OverBase(Base base, CarOnRoad car, Consumer<Rough> told) {

    /** How far down it is where nothing lies below, in centimetres. */
    private static final double NOTHING = -30_000;

    /** The run of it from {@code from}, lying just so where it {@code lies}, else stood on what is there. */
    Walk walk(final Frame from, final boolean lies) {
        final Composed composed = new Composed(base);
        final InScene setting = new InScene(composed.scene(), false);
        final Controls controls = new Controls();
        final GroundIs ground = new GroundIs();
        final Around around = new Around(setting::scene, new Touches().table(), controls, ground);
        final SetDown begins = new SetDown(car, from, lies, around, base.over().apply(new Underneath(setting,
                NOTHING)));
        return new Walk(base.title() + ", driven off the road", (card, look) -> new Dialled(new WorksPlace(card, look,
                composed, setting, Optional.empty(), Optional.of(base.said()), base.called()).weathered(ground::now),
                List.of(ground.dial())),
                new RoughCars(begins, controls, told));
    }
}
