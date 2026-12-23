package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Truly;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.WorksPlace;
import melons.innocent.towers.core.Tower;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * The farmed valley north of the Ao-Tai ridge, as its walk has it, on a card with no window: pictures of it from
 * wherever is said, its woods every tree or baked as is said, brightness true and shadows by rays.
 */
final class ValleySeen implements AutoCloseable {

    /** How its woods are drawn: the steps of its list, in their order. */
    enum Woods { REAL, BAKED, NEAR }

    private final Card card = new Card();
    private final Laid laid = new Laid().asking(card.rays());
    private final Shaded shadows = new Shaded(card, laid, 4_096);
    private final Developing developing = new Developing(card);
    private final RealLand real = new RealLand(new Place("A valley north of the Ao-Tai ridge", 34.055, 107.56, 8_000,
            4_000, new Covering(9_999, 3_500, 3_300)), List.of(), 5);
    private final WorksPlace place;
    private double high = 60;
    private double round = 232;

    ValleySeen() {
        final Base base = new Mapped(real).base("the valley", List.of(new Tower()), List.of(), "0,0,0,10");
        final Composed composed = new Composed(base);
        place = new WorksPlace(card, laid, composed, new InScene(composed.scene(), false), Optional.empty(), Optional
                .of(base.said()), new Called());
    }

    Card card() {
        return card;
    }

    WorksPlace place() {
        return place;
    }

    RealLand real() {
        return real;
    }

    void sun(final double nowHigh, final double nowRound) {
        this.high = nowHigh;
        this.round = nowRound;
    }

    private Dial dial(final String begins) {
        return place.dials().stream().filter(dial -> dial.name().startsWith(begins)).findFirst().orElseThrow();
    }

    void woods(final Woods how) {
        dial("Woods").set(how.ordinal());
    }

    void near(final double metres) {
        dial("Every tree drawn").set(metres);
    }

    /** From so far across and along, in metres, so high over the land there, looking so far round and so far up. */
    Camera camera(final double across, final double along, final double up, final double yaw, final double pitch) {
        final double turned = Math.toRadians(yaw);
        final double tilted = Math.toRadians(pitch);
        final Vec3 ahead = new Vec3(Math.sin(turned) * Math.cos(tilted), Math.sin(tilted), Math.cos(turned) * Math.cos(
                tilted));
        final Vec3 right = new Vec3(Math.cos(turned), 0, -Math.sin(turned));
        return new Camera(new Vec3(100 * across, real.relief().high(100 * across, 100 * along) + 100 * up, 100
                * along), right, ahead.cross(right), ahead, 48, 10);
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
        final Daylight day = new Truly().set(high, round, false);
        place.readied(seen);
        canvas.pictured(place.pictures());
        final Consumer<Pass> casting = pass -> place.drawn(pass, seen);
        final Consumer<Pass> all = pass -> {
            place.drawn(pass, seen);
            place.seenThrough(pass, seen);
        };
        developing.told(canvas, new Asked.Brightness(true, true, 0, 0.02), day.light());
        shadows.drawn(canvas, day.sky(), new Framed(laid, seen, day.light()).brightened(true), laid.rays()
                ? Shadowing.RAYS : Shadowing.PICTURE, new Beam(new Vec3(seen.eye().x(), 0, seen.eye().z()), day.light()
                        .sunTowards(), 12_000, 12_000), casting, all);
    }

    /** How long a frame takes, in thousandths of a second, once what it wants is there. */
    double timed(final Canvas canvas, final Camera seen) {
        settled(seen);
        // for as long as the card takes to come to its full pace from standing idle
        final long idle = System.nanoTime();
        while (System.nanoTime() - idle < 2_000_000_000L) {
            frame(canvas, seen);
        }
        final long began = System.nanoTime();
        for (int picture = 0; picture < 40; picture++) {
            frame(canvas, seen);
        }
        return (System.nanoTime() - began) / 1e6 / 40;
    }

    @Override
    public void close() {
        place.close();
        developing.close();
        shadows.close();
        card.close();
    }
}
