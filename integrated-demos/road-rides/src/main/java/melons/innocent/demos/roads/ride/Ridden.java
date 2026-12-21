package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Where;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Moving;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.tick.Tick;
import melons.innocent.glm.voice.TwinVoice;
import melons.innocent.sound.core.Tunings;
import melons.innocent.sound.device.Outlets;

/**
 * The motorcycle ridden on the road, and the camera behind it, stepped together in the walks' fixed steps, each as its
 * source tells it, kept and checked as any run is: from the keys ({@link Keys}) anywhere on the roads, or by the
 * rider along its way ({@link Rolling}), its readout drawn over the picture; and drawn with its
 * rider on board ({@link Aboard}), put on the card between frames once it is made; and heard, a step of its engine's
 * sound to each step of the ride ({@link Sounding}), from the speakers, or written for its film.
 */
final class Ridden implements Roaming {

    private final Source source;
    private final Optional<Keeping> keeping;
    private final Optional<Skies> skies;
    private final Riding riding;
    private final Aboard aboard;
    private final Rolling rolling;
    private final Readout readout = new Readout();
    private final Moving moving;
    private final Consumer<Balanced> told;
    private Balanced now;
    private Balanced before;
    private Keys keys = new Keys();
    private Behind behind = new Behind();
    private Trail trail;
    private Clock clock = Clock.START;
    private Optional<Seen> seen = Optional.empty();
    private String where = "";
    private long step;
    private Optional<Path> track = Optional.empty();
    private Optional<Sounding> sounding = Optional.empty();

    /**
     * {@code riding} from {@code first}, told by {@code source}, with {@code aboard} on it; each step's machine told
     * to {@code told}.
     */
    Ridden(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies, final Riding riding,
           final Aboard aboard, final Balanced first, final Consumer<Balanced> told) {
        this.aboard = aboard;
        this.source = source;
        this.keeping = keeping;
        this.skies = skies;
        this.riding = riding;
        this.now = first;
        this.before = first;
        this.told = told;
        this.moving = new Moving(first.going().at(), first.going().heading());
        this.where = riding.at(first);
        this.rolling = new Rolling(riding, first);
        this.trail = new Trail(at(first), first.going().heading());
    }

    @Override
    public void inTheWay(final Obstacles blocks) {
        // nothing is in its way but the road's edges, which it is kept within
    }

    @Override
    public double stepped(final double seconds) {
        final Clock.Ticked ticked = clock.advance(seconds);
        clock = ticked.clock();
        for (int done = 0; done < ticked.steps() && !over(); done++) {
            taken(source.step(step + 1, ticked.steps() - done));
        }
        // the rider is put on the card here, between frames: never while one is drawn
        seen.ifPresent(bike -> bike.readied(aboard));
        return ticked.blend();
    }

    private void taken(final Step step) {
        before = now;
        final boolean rode = keys.self();
        keys = keys.stepped(step, Clock.STEP);
        final Tick tick = new Tick(this.step, Ridable.RATE);
        now = rolling.stepped(keys, keys.self() && !rode, tick);
        trail = trail.gone(at(now), now.going().heading());
        sounding().stepped(now, tick);
        behind = behind.scrolled(step.scrolled());
        this.step++;
        moving.stepped(now.going().at(), now.going().heading(), Clock.STEP);
        skies.ifPresent(sky -> sky.stepped(Clock.STEP));
        if (this.step % Ridable.RATE == 0) {
            where = rolling.where();
        }
        told.accept(now);
        final Spot at = now.going().at();
        final Where stood = new Where(at.across(), at.up(), at.along());
        keeping.ifPresent(kept -> kept.kept(this.step, step, stood));
        source.check(this.step).ifPresent(kept -> {
            if (!kept.equals(stood)) {
                throw new IllegalStateException("the replay has gone astray at step " + this.step + ": the machine"
                        + " was at " + stood + ", and the kept run has it at " + kept + "; a rule has changed since");
            }
        });
    }

    /**
     * How the ride is heard, made at its first step: the twin's voice into the film's track where one is asked, else
     * the speakers, unless {@code -Dride.sound=false}; mixed under {@code -Dsound.tuning=} (true unless said).
     */
    private Sounding sounding() {
        if (sounding.isEmpty()) {
            final Outlets outlets = new Outlets();
            final String tuning = System.getProperty("sound.tuning", "");
            final boolean wanted = !"false".equals(System.getProperty("ride.sound", "true"));
            sounding = Optional.of(new Sounding(new TwinVoice().voice(1), now, new Tunings().named(tuning)
                    .orElseThrow(() -> new IllegalArgumentException("no tuning is called " + tuning)),
                    track.map(outlets::file).orElseGet(() -> outlets.live(wanted))));
            System.out.println("the ride heard by " + sounding.get().said());
        }
        return sounding.get();
    }

    @Override
    public boolean recording(final Path track) {
        if ("false".equals(System.getProperty("ride.sound", "true"))) {
            return false;
        }
        this.track = Optional.of(track);
        return true;
    }

    @Override
    public void ended() {
        sounding.ifPresent(Sounding::close);
        sounding = Optional.empty();
    }

    private Vec3 at(final Balanced one) {
        return new Vec3(one.going().at().across(), one.going().at().up(), one.going().at().along());
    }

    private Shown shown(final double blend) {
        return new Blended(before, now).shown(blend);
    }

    @Override
    public boolean over() {
        return source.over(step);
    }

    @Override
    public boolean ends() {
        return source.ends();
    }

    @Override
    public double seconds() {
        return source.ends() ? source.length() * Clock.STEP : Double.POSITIVE_INFINITY;
    }

    @Override
    public Vec3 head(final double blend) {
        return shown(blend).at().plus(new Vec3(0, 120, 0));
    }

    @Override
    public double yaw(final double blend) {
        return shown(blend).heading();
    }

    @Override
    public Camera camera(final double blend) {
        return behind.camera(trail, shown(blend).at());
    }

    @Override
    public Vec3 foot(final double blend) {
        return shown(blend).at();
    }

    @Override
    public List<Courier.Placed> figures(final double blend) {
        return List.of();
    }

    @Override
    public Optional<Motion> motion() {
        return Optional.of(moving.motion());
    }

    @Override
    public void carded(final Card card, final Laid laid) {
        seen = Optional.of(new Seen(riding.bike(), card, laid));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final double blend) {
        seen.ifPresent(bike -> bike.drawn(pass, camera, shown(blend), aboard));
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
        readout.drawn(pass, over, now, where, rolling.self(), aboard.waits());
    }

    @Override
    public void uncarded() {
        seen.ifPresent(Seen::close);
        seen = Optional.empty();
    }
}
