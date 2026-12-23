package melons.innocent.demos.minimap;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Lamps;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Lighting;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Lamping;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Truly;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.villages.Village;
import melons.innocent.grounds.works.Opened;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * The mini map, as its walk has it, on a card with no window: pictures of it from wherever is said, brightness true and
 * shadows by rays.
 */
final class MiniMapSeen implements AutoCloseable {

    /** How long a picture takes on the mean, and the longest of them, in thousandths of a second. */
    record Timed(double mean, double longest) {
    }

    private final Card card = new Card();
    private final Laid laid = new Laid().asking(card.rays());
    private final Shaded shadows = new Shaded(card, laid, 4_096);
    private final Developing developing = new Developing(card);
    private final Village village;
    private final Relief land;
    private final Place place;
    private double high = 48;
    private double round = 232;
    private final Lamps lamps;
    private boolean night;

    MiniMapSeen() {
        final Opened opened = new MiniMap().walk().opened();
        village = (Village) opened.besides().getFirst();
        land = opened.composed().sited().relief();
        place = opened.place(card, laid);
        lamps = card.lamps();
        lamps.filled(new Lamping(place.lights()).packed());
    }

    /** From now on by night, lit by the moon and by the nearest of the map's own lights; or by day. */
    void night(final boolean now) {
        this.night = now;
    }

    Card card() {
        return card;
    }

    Place place() {
        return place;
    }

    Village village() {
        return village;
    }

    void sun(final double nowHigh, final double nowRound) {
        this.high = nowHigh;
        this.round = nowRound;
    }

    /** What is called so, or begins so, in the walk's window, set. */
    void set(final String begins, final double value) {
        final Dial dial = place.dials().stream().filter(one -> one.name().startsWith(begins)).findFirst().orElseThrow();
        dial.set(value);
    }

    /** From so far across and along, in metres, so high over the land there, looking so far round and so far up. */
    Camera camera(final double across, final double along, final double up, final double yaw, final double pitch) {
        return looking(new Vec3(100 * across, land.high(100 * across, 100 * along) + 100 * up, 100 * along), yaw,
                pitch);
    }

    /** From a spot of the world. */
    Camera looking(final Vec3 eye, final double yaw, final double pitch) {
        final double turned = Math.toRadians(yaw);
        final double tilted = Math.toRadians(pitch);
        final Vec3 ahead = new Vec3(Math.sin(turned) * Math.cos(tilted), Math.sin(tilted), Math.cos(turned) * Math.cos(
                tilted));
        final Vec3 right = new Vec3(Math.cos(turned), 0, -Math.sin(turned));
        return new Camera(eye, right, ahead.cross(right), ahead, 48, 10);
    }

    /** Readied for {@code seen} until nothing more is wanted for it. */
    void settled(final Camera seen) {
        place.readied(seen);
        while (!place.settled()) {
            Thread.onSpinWait();
            place.readied(seen);
        }
    }

    Picture taken(final Canvas canvas, final Camera seen) {
        settled(seen);
        frame(canvas, seen);
        return new Picture(canvas.width(), canvas.pixels());
    }

    void frame(final Canvas canvas, final Camera seen) {
        final Daylight day = new Truly().set(high, round, night);
        place.readied(seen);
        final Consumer<Pass> casting = pass -> place.drawn(pass, seen);
        final Consumer<Pass> all = pass -> {
            place.drawn(pass, seen);
            place.seenThrough(pass, seen);
        };
        final Framed.Lamped lit = new Framed.Lamped(night ? Lighting.NEAREST : Lighting.GLOW, 0, 1, 0);
        canvas.lit(night ? Optional.of(lamps) : Optional.empty());
        developing.told(canvas, new Asked.Brightness(true, true, 0, 0.02), day.light());
        shadows.drawn(canvas, day.sky(), new Framed(laid, seen, day.light()).brightened(true).lamped(lit), laid.rays()
                ? Shadowing.RAYS : Shadowing.PICTURE, new Beam(new Vec3(seen.eye().x(), 0, seen.eye().z()), day.light()
                        .sunTowards(), 12_000, 12_000), casting, all);
        canvas.lit(Optional.empty());
    }

    /** How long a frame takes once what it wants is there. */
    Timed timed(final Canvas canvas, final Camera seen) {
        settled(seen);
        // for as long as the card takes to come to its full pace from standing idle
        final long idle = System.nanoTime();
        while (System.nanoTime() - idle < 2_000_000_000L) {
            frame(canvas, seen);
        }
        double all = 0;
        double longest = 0;
        for (int picture = 0; picture < 40; picture++) {
            final long began = System.nanoTime();
            frame(canvas, seen);
            final double took = (System.nanoTime() - began) / 1e6;
            all += took / 40;
            longest = Math.max(longest, took);
        }
        return new Timed(all, longest);
    }

    @Override
    public void close() {
        lamps.close();
        place.close();
        developing.close();
        shadows.close();
        card.close();
    }
}
