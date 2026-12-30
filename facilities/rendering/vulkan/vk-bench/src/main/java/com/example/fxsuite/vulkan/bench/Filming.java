package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.film.Ahead;
import com.example.fxsuite.vulkan.bench.film.Encoder;
import com.example.fxsuite.vulkan.bench.film.Lie;
import com.example.fxsuite.vulkan.bench.film.Sampling;
import com.example.fxsuite.vulkan.bench.film.Shots;
import com.example.fxsuite.vulkan.bench.film.Sight;
import com.example.fxsuite.vulkan.bench.film.Trace;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Refused;
import com.example.fxsuite.vulkan.device.Target;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * A run made into a film, drawn offscreen at the run's own time: {@code rate} frames to a second of the run,
 * however long each takes to draw, so the film is as smooth as its rate wherever it was made. Each frame is drawn
 * as the run stands then, between its last two steps as a window draws it, seen from wherever the shots put the
 * camera; read back; and handed to the encoder. The film is the run's from its first step to its last, and the
 * validation layer is heard after every frame.
 *
 * @param rate   how many frames a second it has
 * @param width  how many pixels wide it is
 * @param height and high
 * @param shots  where its camera is
 * @param sight  how far off it can stand
 * @param whole  whether it looks at the middle of what moves, all of it being what the film is of; or at its head
 * @param over   how many times as wide and as high as that each frame is drawn, to be made smooth of
 * @param sampling how many times over each frame is made, the run going on between them while the shutter is open
 */
public record Filming(double rate, int width, int height, Shots shots, Sight sight, boolean whole,
                      int over, Sampling sampling) {

    /** From how far over a camera what is under it is sought: a little, or one just under the ground finds none. */
    private static final double ABOVE = 100;
    /** How far apart the moments are at which how far off a camera can stand is found, in seconds. */
    private static final double LOOKED = 0.1;

    /**
     * How a frame is drawn: on {@code target}, as {@code camera} sees it, everyone {@code blend} of the way on, for the
     * {@code time}th time, from nothing, of those it is made.
     */
    public interface Drawing {
        void drawn(Target target, Camera camera, double blend, int time);
    }

    public Filming {
        if (!(rate > 0)) {
            throw new IllegalArgumentException("a film has some frames a second: " + rate);
        }
    }

    /** Each frame drawn once, as large as it is. */
    public Filming(final double rate, final int width, final int height, final Shots shots) {
        this(rate, width, height, shots, new Sight(), false, 1, new Sampling());
    }

    /** The encoder for a film made in {@code film} by the FFmpeg that {@code ffmpeg} names. */
    public Encoder encoder(final Path film, final String ffmpeg) {
        return new Encoder(film, width * over, height * over, rate, ffmpeg, over);
    }

    /**
     * {@code roaming}, from where it stands to its end, drawn on {@code card} by {@code drawing} into
     * {@code encoder}.
     */
    public void filmed(final Card card, final Roaming roaming, final Encoder encoder, final Drawing drawing) {
        filmed(card, roaming, roaming.seconds(), encoder, drawing, () -> true);
    }

    /**
     * The same, {@code seconds} of it left from where it stands, for as long as {@code going} says so before each frame
     * but the first: whether it came to its end.
     */
    boolean filmed(final Card card, final Roaming roaming, final double seconds, final Encoder encoder,
                   final Drawing drawing, final BooleanSupplier going) {
        final Shots ending = shots.endingAt(seconds);
        try (Canvas canvas = card.canvas(width * over, height * over)) {
            double blend = 1;
            long frame = 0;
            while (true) {
                for (int time = 0; time < sampling.times(); time++) {
                    blend = time == 0 ? blend : gone(roaming, sampling.apart() / rate, blend);
                    drawing.drawn(canvas, camera(ending, (frame + time * sampling.apart()) / rate, roaming, blend),
                            blend, time);
                }
                encoder.frame(canvas.pixels());
                final List<String> said = card.heard();
                if (!said.isEmpty()) {
                    throw new Refused("the validation layer", String.join("\n", said));
                }
                frame++;
                if (roaming.over()) {
                    return true;
                }
                if (!going.getAsBoolean()) {
                    return false;
                }
                blend = gone(roaming, (1 - (sampling.times() - 1) * sampling.apart()) / rate, blend);
            }
        }
    }

    /** {@code roaming} gone on for {@code seconds}, how far on it is then; where it is over, it stays where it was. */
    private double gone(final Roaming roaming, final double seconds, final double blend) {
        if (roaming.over()) {
            return blend;
        }
        final double now = roaming.stepped(seconds);
        // what the run puts on the card as it goes, put there between frames, as its steps once did
        roaming.readied();
        return now;
    }

    /** Where {@code roaming} is seen from {@code at} seconds on; it told whether that is from outside. */
    private Camera camera(final Shots ending, final double at, final Roaming roaming, final double blend) {
        roaming.outside(!ending.played(at));
        return ending.seen(at, moment(roaming, blend), sight, eye -> under(roaming, eye));
    }

    private Trace.Moment moment(final Roaming roaming, final double blend) {
        return new Trace.Moment(at(roaming, blend), roaming.yaw(blend), roaming.camera(blend));
    }

    /** What of {@code roaming} its camera looks at. */
    Vec3 at(final Roaming roaming, final double blend) {
        return whole ? roaming.middle(blend) : roaming.head(blend);
    }

    private double under(final Roaming roaming, final Vec3 at) {
        return roaming.under(at.plus(new Vec3(0, ABOVE, 0)));
    }

    /**
     * {@code roaming} gone through to its end with nothing drawn, {@code seconds} long: how far off this film's camera
     * can stand with what it looks at in sight.
     */
    Sight looked(final Roaming roaming, final double seconds) {
        final List<Trace.Moment> moments = new ArrayList<>(List.of(moment(roaming, 1)));
        while (!roaming.over()) {
            moments.add(moment(roaming, roaming.stepped(LOOKED)));
        }
        return new Ahead(shots.endingAt(seconds), new Trace(moments, LOOKED), new Lie(eye -> under(roaming,
                eye), eye -> roaming.tops(eye.plus(new Vec3(0, ABOVE, 0))))).sight();
    }

    /**
     * How the picture seen by {@code camera}, {@code at} seconds on, is made the {@code time}th time, {@code head} in
     * focus.
     */
    Taking taking(final Camera camera, final Vec3 head, final double at, final int time) {
        final Sampling through = sampling.at(shots.stop(at, sampling.stop()));
        final double focus = head.minus(camera.eye()).dot(camera.ahead());
        return new Taking(camera, through.taken(camera, time, width, height, focus), light -> light.sunTowards(through
                .shining(light.sunTowards(), time)), time, through.times());
    }
}
