package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Pictured;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.gauges.Gauges;
import melons.innocent.core.motion.Motion;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * The rides' run of several ({@link Together}) as a map with much on it wants it drawn: exactly that run, step by step,
 * but handing each picture what it reads of all of them as a value, so that a picture slow to draw holds up no step;
 * and with a machine nobody is on drawn from as few pieces as it can be ({@link Joined}).
 */
final class Going implements Roaming {

    private final Together all;
    private final Readings readings;

    /** {@code all}, the first of them on {@code bike} where that is there, the rest in {@code cars} in turn. */
    Going(final Together all, final Optional<Glm> bike, final List<GlmCar> cars) {
        this.all = all;
        this.readings = new Readings(all, bike, cars);
    }

    /** The run itself. */
    Together all() {
        return all;
    }

    @Override
    public Optional<Pictured> pictured(final double blend) {
        return readings.read(blend);
    }

    @Override
    public double stepped(final double seconds) {
        return all.stepped(seconds);
    }

    @Override
    public void inTheWay(final Obstacles blocks) {
        all.inTheWay(blocks);
    }

    @Override
    public boolean over() {
        return all.over();
    }

    @Override
    public boolean ends() {
        return all.ends();
    }

    @Override
    public double seconds() {
        return all.seconds();
    }

    @Override
    public Vec3 head(final double blend) {
        return all.head(blend);
    }

    @Override
    public double yaw(final double blend) {
        return all.yaw(blend);
    }

    @Override
    public double tilt(final double blend) {
        return all.tilt(blend);
    }

    @Override
    public void steadied(final boolean steady) {
        all.steadied(steady);
    }

    @Override
    public Camera camera(final double blend) {
        return all.camera(blend);
    }

    @Override
    public Vec3 foot(final double blend) {
        return all.foot(blend);
    }

    @Override
    public List<Courier.Placed> figures(final double blend) {
        return all.figures(blend);
    }

    @Override
    public void outside(final boolean outside) {
        all.outside(outside);
    }

    @Override
    public Vec3 middle(final double blend) {
        return all.middle(blend);
    }

    @Override
    public double large() {
        return all.large();
    }

    @Override
    public double under(final Vec3 eye) {
        return all.under(eye);
    }

    @Override
    public List<Courier.Placed> seen(final double blend) {
        return all.seen(blend);
    }

    @Override
    public Optional<Motion> motion() {
        return all.motion();
    }

    @Override
    public void carded(final Card card, final Laid laid) {
        all.carded(card, laid);
        readings.carded(card, laid);
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final double blend) {
        all.drawn(pass, camera, blend);
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
        all.overlaid(pass, over, blend);
    }

    @Override
    public void readied() {
        all.readied();
    }

    @Override
    public void gauged(final Gauges gauges) {
        all.gauged(gauges);
    }

    @Override
    public boolean recording(final Path track) {
        return all.recording(track);
    }

    @Override
    public void ended() {
        all.ended();
    }

    @Override
    public void uncarded() {
        readings.close();
        all.uncarded();
    }
}
