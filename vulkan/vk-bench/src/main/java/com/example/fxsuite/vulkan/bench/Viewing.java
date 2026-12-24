package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Counted;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Spent;
import com.example.fxsuite.vulkan.device.Target;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Consumer;

/**
 * A place looked at with nobody going about in it: from wherever is said, in whatever light is asked, as a walk would
 * draw it but for its figures, the sun's own disc and what is laid over the picture. For a bench that sets one drawing
 * of a thing beside another, and for whoever pictures or times a place: so two pictures of one view differ by what was
 * drawn and by nothing else, each exposed by the light alone and never by what is in view.
 */
public final class Viewing implements AutoCloseable {

    private static final int PIXELS = 4_096;
    private static final double MILLION = 1e6;
    /** How long is drawn before anything is timed, for the card to come to its full pace from standing idle. */
    private static final long WARMED = 2_000_000_000L;
    private static final int TIMED = 40;

    private final Laid laid;
    private final Asked asked;
    private final Skies skies;
    private final Shaded shadows;
    private final Developing developing;
    private final Lamplighter lamps;
    private final double shaded;
    /** How far a point is eased before a ray is sent from it, where that is not as usual. */
    private OptionalDouble easing = OptionalDouble.empty();

    /**
     * How long a frame takes on the mean and the longest of those timed, in thousandths of a second; how much of it is
     * writing its commands and how much the card's doing them; and what is drawn in one.
     */
    public record Took(double mean, double longest, double written, double carded, Counted counted) {

        public String said() {
            return String.format(Locale.ENGLISH, "%.1f ms a frame (%.1f at most): %.1f to write its commands, %.1f the"
                    + " card; %,.0f triangles in %,d draws", mean, longest, written, carded, counted.triangles(),
                    counted.draws());
        }
    }

    /** One on {@code card}, whose looks are laid out as {@code laid} says, its light what {@code asked} asks. */
    public Viewing(final Card card, final Laid laid, final Asked asked) {
        this(card, laid, asked, 120);
    }

    /** The same, the sun's own picture, where shadows are found by it, covering so many metres round the eye. */
    public Viewing(final Card card, final Laid laid, final Asked asked, final double metres) {
        this.laid = laid;
        this.asked = asked;
        this.skies = new Skies(asked);
        this.shaded = 100 * metres;
        this.shadows = new Shaded(card, laid, PIXELS);
        this.developing = new Developing(card);
        this.lamps = new Lamplighter(card, false);
    }

    /** The ways shadows can be found here. */
    public List<Shadowing> offered() {
        return shadows.offered();
    }

    /** From now on a point is eased so many centimetres the way it faces before a ray is sent from it. */
    public void eased(final double centimetres) {
        easing = OptionalDouble.of(centimetres);
    }

    /** The light and the sky it is looked at in. */
    public Skies skies() {
        return skies;
    }

    /** {@code place} readied for {@code camera} until all that is to be drawn for it is on the card. */
    public void settled(final Place place, final Camera camera) {
        place.readied(camera);
        while (!place.settled()) {
            Thread.onSpinWait();
            place.readied(camera);
        }
    }

    /** One frame of {@code place} on {@code target}, as {@code camera} sees it: readied for it, as far as it is. */
    public void frame(final Target target, final Place place, final Camera camera) {
        place.readied(camera);
        drawn(target, place, camera);
    }

    /** The same, of a place as it was last readied: for a second view from one eye, as through a longer lens. */
    public void drawn(final Target target, final Place place, final Camera camera) {
        drawn(target, place, camera, pass -> { });
    }

    /** The same, with whatever {@code over} draws laid over the finished picture. */
    public void drawn(final Target target, final Place place, final Camera camera, final Consumer<Pass> over) {
        final Daylight time = skies.lit();
        final Asked.Brightness said = asked.brightness();
        final Asked.Brightness brightness = new Asked.Brightness(said.offered(), said.truly(), said.stops(), said
                .glow());
        developing.told(target, brightness, time.light());
        final Framed usual = new Framed(laid, camera, time.light()).mirroring(asked.mirrored()).brightened(brightness
                .truly()).lamped(lamps.lamped(asked, 0, 1));
        final Framed framed = easing.isPresent() ? usual.eased(easing.getAsDouble()) : usual;
        lamps.lit(target, asked, place);
        final Consumer<Pass> all = pass -> {
            place.drawn(pass, camera);
            place.seenThrough(pass, camera);
        };
        final Consumer<Pass> whole = all.andThen(Pass::laidOver).andThen(over);
        if (asked.shadowed()) {
            final Vec3 round = new Vec3(camera.eye().x(), 0, camera.eye().z());
            shadows.drawn(target, time.sky(), framed, asked.shadowing(), new Beam(round, time.light().sunTowards(),
                    shaded, shaded), all, whole);
        } else {
            target.drawn(time.sky(), framed.filling((double) target.width() / target.height()), whole);
        }
        target.lit(Optional.empty());
    }

    /**
     * The colour, as a screen takes it, where there is nothing but sky, on a picture like {@code canvas}, which it is
     * drawn on: for whoever is to tell what is of a place in a picture from what is not.
     */
    public int open(final Canvas canvas) {
        final Vec3 across = new Vec3(1, 0, 0);
        final Vec3 up = new Vec3(0, 1, 0);
        drawn(canvas, new Nowhere(), new Camera(new Vec3(0, 0, 0), across, up, new Vec3(0, 0, 1), 48, 10));
        return canvas.pixels()[0];
    }

    /** A place with nothing in it. */
    private static final class Nowhere implements Place {

        @Override
        public Obstacles inTheWay() {
            return Obstacles.NONE;
        }

        @Override
        public void drawn(final Pass pass, final Camera camera) {
            // nothing stands there
        }

        @Override
        public void close() {
            // and nothing of it is on the card
        }
    }

    /** {@code place} pictured on {@code canvas} once all that {@code camera} sees of it is there. */
    public Picture taken(final Canvas canvas, final Place place, final Camera camera) {
        settled(place, camera);
        frame(canvas, place, camera);
        return new Picture(canvas.width(), canvas.pixels());
    }

    /** What a frame of {@code place} takes on {@code canvas}, once all that {@code camera} sees of it is there. */
    public Took timed(final Card card, final Canvas canvas, final Place place, final Camera camera) {
        settled(place, camera);
        final long idle = System.nanoTime();
        while (System.nanoTime() - idle < WARMED) {
            frame(canvas, place, camera);
        }
        card.spent();
        card.counted();
        double all = 0;
        double longest = 0;
        for (int picture = 0; picture < TIMED; picture++) {
            final long began = System.nanoTime();
            frame(canvas, place, camera);
            final double took = (System.nanoTime() - began) / MILLION;
            all += took;
            longest = Math.max(longest, took);
        }
        final Spent spent = card.spent();
        final Counted counted = card.counted();
        return new Took(all / TIMED, longest, spent.recorded() / TIMED, spent.done() / TIMED, new Counted(counted
                .triangles() / TIMED, counted.draws() / TIMED));
    }

    @Override
    public void close() {
        lamps.close();
        developing.close();
        shadows.close();
    }
}
