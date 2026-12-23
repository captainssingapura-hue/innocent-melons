package melons.innocent.demos.minimap;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.Viewing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.villages.Village;
import melons.innocent.grounds.works.Opened;

/**
 * The mini map, as its walk has it, on a card with no window: pictures of it from wherever is said, brightness true and
 * shadows by rays.
 */
final class MiniMapSeen implements AutoCloseable {

    private final Card card = new Card();
    private final Asked asked = new Asked(1, true, new Asked.Sun(48, 232));
    private final Viewing viewing;
    private final Village village;
    private final Relief land;
    private final Place place;

    MiniMapSeen() {
        final Laid laid = new Laid().asking(card.rays());
        asked.brightness(new Asked.Brightness(true, true, 0, 0.02));
        viewing = new Viewing(card, laid, asked);
        final Opened opened = new MiniMap().walk().opened();
        village = (Village) opened.besides().getFirst();
        land = opened.composed().sited().relief();
        place = opened.place(card, laid);
    }

    /** From now on by night, lit by the moon and by the nearest of the map's own lights; or by day. */
    void night(final boolean now) {
        asked.night(now);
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
        asked.sun(nowHigh, nowRound);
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
        viewing.settled(place, seen);
    }

    Picture taken(final Canvas canvas, final Camera seen) {
        return viewing.taken(canvas, place, seen);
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
