package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Target;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * How a walk's frame is drawn: the ground, the place, and every figure as the picture reads its run, on a target as a
 * camera sees it, the place readied for that camera first. A figure looks where the run's player looked, wherever the
 * camera is. With shadows, the place and the figures cast them and the ground casts none; they are found the way last
 * asked for: from the sun's picture of the ground round the lead, drawn first, or by rays toward the sun.
 *
 * <p>A place's being readied is begun, and it is told how its observer moves and asked what is in the way, while the
 * run is held still: a place may change there whatever the run's steps read. What is left of being readied, its being
 * loaded, is done with the run let go where a value was handed over. It is drawn ({@code drawn}, {@code seenThrough},
 * {@code laidOver}, its lights) while a run that hands over a value steps on: it is to draw only what it made in being
 * readied, or what no step changes.
 *
 * @param staged what a frame is drawn of
 * @param skies  the light and the sky
 * @param asked  what the walk's window asks
 * @param laid   the layouts of every look
 * @param shaded how wide the ground the sun's picture covers round the lead is, in centimetres
 * @param captions what is laid over it
 */
record Picturing(Staged staged, Skies skies, Asked asked, Laid laid, double shaded, Captions captions) {

    /**
     * One frame on {@code target}, as {@code camera} sees {@code pictured}, {@code seconds} after the one before: its
     * place readied and its sky taken while {@code held} holds the run still; and the run let go as soon as nothing
     * more is read of it: at once, where it {@code handed} over a value, else once the last of the frame that reads
     * it is written down for the card.
     */
    void frame(final Target target, final Roaming roaming, final Pictured pictured, final Camera camera,
               final double seconds, final Held held, final boolean handed) {
        held.held();
        final Asked.Brightness brightness = asked.brightness();
        final Moment moment = readied(roaming, pictured, camera);
        if (handed) {
            held.let();
        }
        staged.place().loaded(camera);
        drawn(target, moment, pictured, camera, seconds, brightness, held);
        held.let();
        if (staged.developing().unmetered(brightness)) {
            // the first frame that follows the view is drawn again, exposed by what the first showed
            frame(target, roaming, pictured, camera, 0, held, handed);
        }
    }

    /**
     * One of the times a film's frame is made on {@code target}, {@code taking} saying which and how; {@code seconds}
     * after the frame before. Nothing steps the run while it is.
     */
    void taken(final Target target, final Roaming roaming, final Pictured pictured, final Taking taking,
               final double seconds) {
        final Moment moment = readied(roaming, pictured, taking.camera());
        staged.place().loaded(taking.camera());
        if (taking.time() == 0) {
            staged.developing().told(target, asked.brightness(), moment.time().light(), seconds);
        }
        staged.lamps().lit(target, asked, staged.place());
        made(target, moment, pictured, taking, new Unheld());
        if (taking.last()) {
            begunOn();
        }
    }

    /** A moment of {@code roaming} gone past with no picture of it: its place readied all the same, where it is. */
    void passed(final Roaming roaming) {
        final Pictured pictured = new Asking(roaming, 1);
        roaming.readied();
        readied(roaming, pictured, pictured.camera());
        staged.place().loaded(pictured.camera());
    }

    /** The place's being readied begun, told how {@code pictured}'s lead moves; and the sky as it now is. */
    private Moment readied(final Roaming roaming, final Pictured pictured, final Camera camera) {
        pictured.motion().ifPresent(staged.place()::moving);
        staged.place().begun(camera);
        staged.place().rearranged().ifPresent(roaming::inTheWay);
        return new Moment(skies.lit(), skies.orbs());
    }

    private void drawn(final Target target, final Moment moment, final Pictured pictured, final Camera camera,
                       final double seconds, final Asked.Brightness brightness, final Held held) {
        staged.developing().told(target, brightness, moment.time().light(), seconds);
        // lit by the lights the place says, where they light anything; made as many times over as asked, and gathered
        staged.lamps().lit(target, asked, staged.place());
        final int times = staged.lamps().times(asked, staged.place());
        for (int time = 0; time < times; time++) {
            made(target, moment, pictured, new Taking(camera, camera, UnaryOperator.identity(), time, times), held);
        }
        begunOn();
    }

    /** The next frame begun on: made once, unless it is said. */
    private void begunOn() {
        staged.developing().gathering(0, 1);
        staged.lamps().next();
    }

    /** One of the times a frame is made, the run {@code held} until the last has read all it reads of it. */
    private void made(final Target target, final Moment moment, final Pictured pictured, final Taking taking,
                      final Held held) {
        // shadows are cast by every figure whole; the picture shows them as whoever's view it is sees them
        final List<Courier.Placed> whole = pictured.figures();
        final List<Courier.Placed> seen = pictured.seen();
        final double aspect = (double) target.width() / target.height();
        final Daylight time = moment.time();
        final Camera camera = taking.through();
        final Light lit = taking.lit().apply(time.light());
        final Framed framed = new Framed(laid, camera, lit).mirroring(asked.mirrored()).brightened(asked.brightness()
                .truly()).lamped(staged.lamps().lamped(asked, taking.time(), taking.times()));
        if (asked.spread()) {
            staged.developing().spreading(camera, target.height());
        } else {
            staged.developing().unspread();
        }
        final Function<List<Courier.Placed>, Consumer<Pass>> stood = figures -> pass -> {
            staged.place().drawn(pass, camera);
            staged.cast().figure(pass, figures, camera);
            pictured.drawn(pass, camera);
            // last, what is seen through: it is laid over all the rest, and leaves nothing in the sun's picture
            staged.place().seenThrough(pass, camera);
        };
        final Consumer<Pass> standing = stood.apply(whole);
        final Consumer<Pass> all = pass -> {
            staged.heavens().drawn(pass, camera, moment.orbs(), time.sky());
            if (staged.place().onTheFlat()) {
                staged.cast().ground(pass, camera);
            }
            stood.apply(seen).accept(pass);
            // what is laid over the picture is laid over it as it is shown, whatever its brightness
            pass.laidOver();
            final Overlay.Over over = staged.overlay().over(taking.camera(), aspect);
            captions.laid(pass, over, () -> {
                staged.place().laidOver(pass, taking.camera());
                pictured.overlaid(pass, over);
            });
            if (taking.last()) {
                // nothing more of the run is read for this frame: it may step on while the card draws it
                held.let();
            }
        };
        staged.developing().gathering(taking.time(), taking.times());
        if (asked.shadowed()) {
            final Beam beam = new Beam(pictured.foot(), lit.sunTowards(), shaded, shaded);
            staged.shadows().drawn(target, time.sky(), framed, asked.shadowing(), beam, standing, all);
        } else {
            target.drawn(time.sky(), framed.filling(aspect), all);
        }
    }
}
