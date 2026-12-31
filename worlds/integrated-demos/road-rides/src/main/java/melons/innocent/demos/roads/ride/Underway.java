package melons.innocent.demos.roads.ride;

import java.util.Map;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.tick.Tick;

import java.util.List;
import java.util.Optional;

/**
 * A vehicle gone about in, as one step leaves it, moved by the engine for its sort: over the ground on its wheels
 * ({@link Rolled}), or through the air ({@link Aloft}). Whoever drives one need not know which.
 */
interface Underway {

    /** The vehicle, with what it is seen by. */
    InHand hand();

    /** It as what stands on wheels is known: where it is, for the map, its laps and what sets it down. */
    Rough it();

    /** What its engine is heard as. */
    Running running();

    /** It a tick on, told {@code step}, among what is round it there. */
    Underway stepped(Step step, Around around, Tick tick);

    /** It a tick on with nobody in it, standing still: only what turns in it runs down. */
    default Underway left(final Tick tick) {
        return this;
    }

    /** It a tick on with nobody in it yet, come down on what it has been set over. */
    default Underway settling(final Around around, final Tick tick) {
        return stepped(new Step(), around, tick);
    }

    /** It set down as {@code there} is. */
    Underway set(Rough there);

    /** It as it is drawn, {@code blend} of the way on from {@code before}. */
    RoughShown shown(Underway before, double blend);

    /** Whether it can leave the ground, and how high it is is asked. */
    boolean flies();

    /** Whether it has brakes, and how it last stopped by them is told. */
    default boolean brakes() {
        return true;
    }

    /** What is left of {@code step} to look round with, once it has been told what it goes by. */
    default Step looks(final Step step) {
        return step;
    }

    /** What whoever is in it reads over the picture, seen from {@code view}, so {@code high} over what is under it. */
    void read(Pass pass, Overlay.Over over, View view, Optional<Laps> laps, double high);

    /** The same for the console, in lines. */
    List<String> said();

    /** What it is doing, in one line. */
    String logged();

    /** What a dashboard in it is wired to, by name, it going {@code high} over what is under it. */
    default Map<String, Wire> wires(final double high) {
        return Map.of();
    }
}
