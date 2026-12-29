package melons.innocent.demos.roads.ride;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.shade.Laid;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Frame;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Besides;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.WorksPlace;

/**
 * A car moved by the off-road engine over all that a base comes to, wherever it is set down.
 *
 * @param base    the base
 * @param besides what is on it besides what is composed on it
 * @param garage  the vehicles to choose from, and which is driven to begin with
 * @param told    what is told of the car each step
 */
record OverBase(Base base, List<Besides> besides, Garage garage, Consumer<Rough> told) {

    /** How far down it is where nothing lies below, in centimetres. */
    private static final double NOTHING = -30_000;

    /** The run of it from {@code from}, lying just so where it {@code lies}, else stood on what is there. */
    Walk walk(final Frame from, final boolean lies) {
        final Composed composed = new Composed(base);
        final InScene setting = new InScene(besides.stream().reduce(composed.scene().changes(), (all, one) -> one.into(
                all), (some, others) -> others).scene(), false);
        final Controls controls = new Controls(garage);
        final GroundIs ground = new GroundIs();
        final Around around = new Around(setting::scene, new Touches().table(), controls, ground);
        final SetDown begins = new SetDown(garage.first(), from, lies, around, base.over().apply(new Underneath(setting,
                NOTHING)));
        return new Walk(base.title() + ", driven off the road", (card, look) -> new Dialled(with(card, look,
                new WorksPlace(card, look, composed, setting, Optional.empty(), Optional.of(base.said()), base.called())
                        .weathered(ground::now), setting), List.of(ground.dial())),
                new RoughCars(begins, controls, told));
    }

    /** {@code works} with whatever else is on the base drawn as well. */
    private Place with(final Card card, final Laid look, final WorksPlace works, final InScene setting) {
        Place place = works;
        for (final Besides one : besides) {
            place = one.drawn(card, look, place, works.gallery(), setting::scene);
        }
        return place;
    }
}
