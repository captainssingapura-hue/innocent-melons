package melons.innocent.demos.roads.ride;

import java.util.function.DoubleFunction;
import melons.innocent.figures.walked.Picked;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.flight.SelfDrawn;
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
    /** And for whoever goes on foot. */
    private static final double FOOT = -30_000;

    /** How it begins at a spot. */
    enum Begins {
        /** Lying just so, as on a road. */
        LYING,
        /** Stood there on whatever is there. */
        STOOD,
        /** Stood on the nearest spot to it that it can be driven on from. */
        NEAR
    }

    /**
     * What all that goes about there has in common.
     *
     * @param opened   the walk opened
     * @param controls what can be set in the console
     * @param ground   what state the ground is in
     * @param winds    how the wind blows
     * @param there    the first of the garage set down where it begins, or whatever stands there
     */
    private record Open(Opened opened, Controls controls, GroundIs ground, Winds winds, SetDown there) {
    }

    /** It opened, {@code car} to begin at {@code from}, lying just so or not. */
    private Open open(final Driveable car, final Frame from, final boolean lies) {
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
        return new Open(opened, controls, ground, winds, new SetDown(car, from, lies, around, below, wet, base
                .courses(), crowns));
    }

    /** What puts it on the card, {@code engines} to be chosen from where someone walks. */
    private BiFunction<Card, Laid, Place> placed(final Open open, final Optional<Engines> engines) {
        final Base base = over.base();
        final InScene setting = open.opened().setting();
        final BiFunction<Card, Laid, Place> placed = placing.map(one -> one.apply(open.opened())).orElse((card, look) ->
                with(card, look, new WorksPlace(card, look, open.opened().composed(), setting, engines, Optional.of(
                        base.said()), base.called()).weathered(open.ground()::now), setting));
        return (card, look) -> new Dialled(placed.apply(card, look), List.of(open.ground().dial()), open.winds()
                .dials());
    }

    /** The run of it from {@code from}, as it {@code begins} there. */
    Walk walk(final Frame from, final Begins begins) {
        final Open open = open(garage.first(), from, begins == Begins.LYING);
        final InScene setting = open.opened().setting();
        return new Walk(over.base().title() + ", driven off the road", placed(open, Optional.empty()), new RoughCars(
                begins == Begins.NEAR ? open.there().drivable() : open.there(), open.controls(), told.andThen(now ->
                        ticked(setting)), setting::aside));
    }

    /** The run with a figure on foot at {@code from} and {@code cars} standing by, one at least. */
    Walk afoot(final Frame from, final List<Fleet.Called> cars) {
        return afoot(from, cars, Optional.empty());
    }

    /** The same, they in line on a {@code road}, as that lies so many metres on. */
    Walk afoot(final Frame from, final List<Fleet.Called> cars, final Optional<DoubleFunction<Frame>> road) {
        final Open open = open(cars.getFirst().car(), from, false);
        final InScene setting = open.opened().setting();
        final Engines walking = open.opened().walking();
        final Optional<SelfDrawn> drawn = new Picked(System.getProperty("figure", "bot")).flier();
        // a figure that draws itself holds itself at rest too: the engines are told one is worn
        walking.worn(drawn.isPresent() ? 1 : 0);
        return new Walk(over.base().title() + ", on foot, by land and by air", placed(open, Optional.of(walking)), new
                Fleet(open.there(), cars, open.controls(), garage.strips(), over.base().natural()::high, setting,
                        walking, over.base().over().apply(new Underneath(setting, FOOT)), drawn, () -> ticked(
                                setting), road));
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
