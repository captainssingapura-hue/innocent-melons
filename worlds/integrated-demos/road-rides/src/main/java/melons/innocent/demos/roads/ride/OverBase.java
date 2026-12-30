package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.flight.Below;
import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Besides;
import melons.innocent.grounds.works.Opened;
import melons.innocent.grounds.works.WorksPlace;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A car moved by the off-road engine over all that a walk goes about in, wherever it is set down. What moves there of
 * itself, as a lift does, goes on moving.
 *
 * @param over    the walk
 * @param placing what puts it on the card, where that is not as usual
 * @param garage  the vehicles to choose from, and which is driven to begin with
 * @param told    what is told of the car each step
 */
record OverBase(BaseWalk over, Optional<Function<Opened, BiFunction<Card, Laid, Place>>> placing, Garage garage,
                Consumer<Rough> told) {

    /** How far down it is where nothing lies below, in centimetres: far under any land. */
    private static final double NOTHING = -10_000_000;

    /** How it begins at a spot. */
    enum Begins {
        /** Lying just so, as on a road. */
        LYING,
        /** Stood there on whatever is there. */
        STOOD,
        /** Stood on the nearest spot to it that it can be driven on from. */
        NEAR
    }

    /** The run of it from {@code from}, as it {@code begins} there. */
    Walk walk(final Frame from, final Begins begins) {
        final Opened opened = over.opened();
        final Base base = over.base();
        final InScene setting = opened.setting();
        final Controls controls = new Controls(garage);
        final GroundIs ground = new GroundIs();
        final Winds winds = new Winds(new Winds.Over(base.natural()::high), base.called().datum() / 100);
        final Below below = base.over().apply(new Underneath(setting, NOTHING));
        final Crowns crowns = new Crowns.Of(base.natural());
        final Wet wet = new Wet.Of(base.natural());
        final Around around = new Around(setting::scene, new Touches().table(), controls, ground, winds,
                new LooksDown(below, crowns, wet));
        final SetDown there = new SetDown(garage.first(), from, begins == Begins.LYING, around, below, wet, base
                .courses(), crowns);
        final BiFunction<Card, Laid, Place> placed = placing.map(one -> one.apply(opened)).orElse((card, look) -> with(
                card, look, new WorksPlace(card, look, opened.composed(), setting, Optional.empty(), Optional.of(base
                        .said()), base.called()).weathered(ground::now), setting));
        return new Walk(base.title() + ", driven off the road", (card, look) -> new Dialled(placed.apply(card, look),
                List.of(ground.dial()), winds.dials()), new RoughCars(begins == Begins.NEAR ? there.drivable() : there,
                        controls, told.andThen(now -> ticked(setting)), setting::aside));
    }

    /** What moves there of itself moved on by a step. */
    private void ticked(final InScene setting) {
        final Scene before = setting.scene();
        Scene now = before;
        for (final Besides one : over.besides()) {
            now = one.ticked(now, Clock.STEP);
        }
        if (now != before) {
            setting.become(now);
        }
    }

    /** {@code works} with whatever else is on the base drawn as well. */
    private Place with(final Card card, final Laid look, final WorksPlace works, final InScene setting) {
        Place place = works;
        for (final Besides one : over.besides()) {
            place = one.drawn(card, look, place, works.gallery(), setting::scene);
        }
        return place;
    }
}
