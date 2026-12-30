package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.develop.Adapting;
import com.example.fxsuite.vulkan.develop.Developed;
import com.example.fxsuite.vulkan.develop.Exposure;
import com.example.fxsuite.vulkan.develop.Metered;
import com.example.fxsuite.vulkan.develop.Spread;
import com.example.fxsuite.vulkan.develop.Viewed;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Covering;
import com.example.fxsuite.vulkan.device.Target;
import com.example.fxsuite.vulkan.device.Wide;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.List;
import java.util.Optional;

/**
 * Frames of true brightness made into photographs, on the card: a wide picture each frame is drawn on, the looks
 * that bring it onto what is shown ({@link Developed}), its glow spread over four levels, and the meter that reads
 * how bright the picture in view is ({@link Metered}). All of it is built once, when this is made, so asking for
 * true brightness or not, more exposure or less, more glow or none builds nothing.
 *
 * <p>The exposure is the light's meter's ({@link Exposure}) or, where it follows the view, what the picture's meter
 * read of the frame before ({@link Viewed}), within bounds round the light's; come round to as an eye does
 * ({@link Adapting}), by the time each frame is told it takes. Until a frame has been read it is the light's.
 */
public final class Developing implements AutoCloseable {

    /** How many levels the glow is spread over: each half as wide as the one before. */
    private static final int LEVELS = 4;

    private final Developed developed = new Developed(LEVELS);
    private final Metered metered = new Metered();
    private final Adapting adapting = new Adapting();
    private final Covering down;
    private final Covering up;
    private final Covering last;
    private final Covering first;
    private final Covering reduce;
    private final Covering gather;
    private final Covering added;
    private final Wide wide;
    /** Light spread under what says it spreads it, as skin does: one look, drawn across and then down. */
    private final Spread spread = new Spread();
    private final Covering spreading;
    private double ev;

    /** All of it built on {@code card}. */
    public Developing(final Card card) {
        this.down = card.covering(developed.down(), developed.downward(), Covering.Onto.WIDE);
        this.up = card.covering(developed.up(), developed.upward(), Covering.Onto.WIDE_ADDED);
        this.last = card.covering(developed.last(), developed.lastly(), Covering.Onto.SHOWN);
        this.first = card.covering(metered.first(), metered.firstly(), Covering.Onto.WIDE);
        this.reduce = card.covering(metered.reduce(), metered.reduced(), Covering.Onto.WIDE);
        this.gather = card.covering(developed.gathering(), developed.gathered(), Covering.Onto.WIDE);
        this.added = card.covering(developed.gathering(), developed.gathered(), Covering.Onto.WIDE_ADDED);
        this.wide = card.wide(down, up, last, LEVELS, first, reduce, gather, added);
        this.spreading = card.covering(spread.covered(), spread.spreading(), Covering.Onto.WIDE);
    }

    /**
     * Frames of true brightness, from the next on, have light spread under whatever surface says it spreads it:
     * {@code camera} being what they are seen by and {@code tall} how many pixels high they are. Asked again for each
     * frame whose camera or size may be another.
     */
    public void spreading(final Camera camera, final int tall) {
        wide.reworked(List.of(spreading, spreading), List.of(
                spread.told(true, tall, camera.fieldOfView(), camera.near()),
                spread.told(false, tall, camera.fieldOfView(), camera.near())));
    }

    /** Frames from the next on have no light spread under anything, as they had before any was asked. */
    public void unspread() {
        wide.reworked(List.of(), List.of());
    }

    /**
     * {@code target} told how the next frame is to be drawn on it: as {@code brightness} asks, true and exposed as
     * above, {@code light} being what the frame is lit by and {@code seconds} how long since the frame before; its
     * glow as asked; or as it always was.
     */
    public void told(final Target target, final Asked.Brightness brightness, final Light light,
                     final double seconds) {
        if (!brightness.truly()) {
            adapting.forgotten();
            target.widened(Optional.empty());
            return;
        }
        final Exposure exposure = new Exposure(brightness.stops());
        final double lit = exposure.metered(light);
        // a reading that is not a number, as from a picture with something past what it keeps in it, is passed over
        final Optional<double[]> read = brightness.follows() ? wide.reading().filter(pixel -> java.util.Arrays
                .stream(pixel).allMatch(Double::isFinite)) : Optional.empty();
        if (read.isPresent() || !brightness.follows()) {
            ev = adapting.toward(read.map(pixel -> new Viewed(pixel).ev(lit)).orElse(lit), seconds);
        } else if (!adapting.begun()) {
            // nothing read yet: the light's meter, until a frame shows what is in view
            ev = lit;
        }
        wide.told(developed.downwards(), developed.upwards(), developed.lastly(exposure.scale(ev),
                brightness.glow()), brightness.glow() > 0);
        wide.metered(metered.metering(), metered.reducing(), brightness.follows());
        target.widened(Optional.of(wide));
    }

    /** The same, for a picture drawn by itself: its exposure taken at once, not come round to. */
    public void told(final Target target, final Asked.Brightness brightness, final Light light) {
        adapting.forgotten();
        told(target, brightness, light, 0);
    }

    /**
     * Whether the frame just told follows the view but had nothing read to follow yet, so is exposed by the light's
     * meter alone: drawn again, it is exposed by what it shows.
     */
    public boolean unmetered(final Asked.Brightness brightness) {
        return brightness.truly() && brightness.follows() && !adapting.begun();
    }

    /**
     * The next frame drawn as the {@code time}th, from nothing, of {@code times} its one picture is made of, gathered
     * as light before it is developed: each a share alike of the whole. Once, as a frame always was.
     */
    public void gathering(final int time, final int times) {
        wide.gathering(time, times, developed.gathered(1.0 / times), developed.gathered(1));
    }

    /** The exposure value the last frame was told, before any stops. */
    public double ev() {
        return ev;
    }

    @Override
    public void close() {
        wide.close();
        spreading.close();
        added.close();
        gather.close();
        reduce.close();
        first.close();
        last.close();
        up.close();
        down.close();
    }
}
