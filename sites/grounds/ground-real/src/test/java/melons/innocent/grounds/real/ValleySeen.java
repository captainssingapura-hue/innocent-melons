package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.bake.Difference;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Viewing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.WorksPlace;
import melons.innocent.towers.core.Tower;

import java.util.List;
import java.util.Optional;

/**
 * The farmed valley north of the Ao-Tai ridge, as its walk has it, on a card with no window: pictures of it from
 * wherever is said, brightness true and shadows by rays. Its woods are drawn with its ground, as any land's are; or, to
 * study that way of drawing them, every tree or baked as is said.
 */
final class ValleySeen implements AutoCloseable {

    /** How its woods are drawn: the steps of its list, in their order. */
    enum Woods { REAL, BAKED, NEAR }

    private final Card card = new Card();
    private final Asked asked = new Asked(1, true, new Asked.Sun(60, 232));
    private final Viewing viewing;
    private static final String WOODS = "land.woods";
    private final RealLand real;
    private final WorksPlace place;

    /** Its woods drawn with its ground, or, where they are {@code baked}, by themselves. */
    ValleySeen(final boolean baked) {
        real = land(baked);
        final Laid laid = new Laid().asking(card.rays());
        asked.brightness(new Asked.Brightness(true, true, 0, 0.02));
        viewing = new Viewing(card, laid, asked);
        final Base base = new Mapped(real).base("the valley", List.of(new Tower()), List.of(), "0,0,0,10");
        final Composed composed = new Composed(base);
        place = new WorksPlace(card, laid, composed, new InScene(composed.scene(), false), Optional.empty(), Optional
                .of(base.said()), new Called());
    }

    private RealLand land(final boolean baked) {
        final String before = System.getProperty(WOODS);
        System.setProperty(WOODS, baked ? "none" : "rule");
        try {
            return new RealLand(new Valley().place(), List.of(), 5);
        } finally {
            if (before == null) {
                System.clearProperty(WOODS);
            } else {
                System.setProperty(WOODS, before);
            }
        }
    }

    Card card() {
        return card;
    }

    Asked asked() {
        return asked;
    }

    Viewing viewing() {
        return viewing;
    }

    RealLand land() {
        return real;
    }

    /** Another view of it in the same light, whose sun's own picture covers so many metres round the eye. */
    Viewing wider(final double metres) {
        return new Viewing(card, new Laid().asking(card.rays()), asked, metres);
    }

    WorksPlace place() {
        return place;
    }

    void sun(final double high, final double round) {
        asked.sun(high, round);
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
        viewing.settled(place, seen);
    }

    Picture taken(final Canvas canvas, final Camera seen) {
        return viewing.taken(canvas, place, seen);
    }

    /** How {@code other}, of the same view in the same light, differs from {@code real}. */
    Difference difference(final Canvas canvas, final Picture one, final Picture other) {
        return new Difference(one, other, viewing.open(canvas));
    }

    void frame(final Canvas canvas, final Camera seen) {
        viewing.frame(canvas, place, seen);
    }

    /** What a frame takes, once what it wants is there. */
    Viewing.Took timed(final Canvas canvas, final Camera seen) {
        return viewing.timed(card, canvas, place, seen);
    }

    @Override
    public void close() {
        place.close();
        viewing.close();
        card.close();
    }
}
