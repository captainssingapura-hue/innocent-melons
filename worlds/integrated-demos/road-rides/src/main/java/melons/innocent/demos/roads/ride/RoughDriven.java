package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Pictured;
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
import melons.innocent.core.gauges.Gauges;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Moving;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.tick.Tick;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * A car driven wherever its wheels take it, or an aircraft flown, each by the engine for its sort ({@link Underway}),
 * and the camera following it: stepped together in the walks' fixed steps, each as its source tells it, kept and
 * checked as any run is, and told from the keys. Before each step what is round the car is gathered for its engine, and
 * nothing else is told it of where it is: no road, no edge and no height.
 */
final class RoughDriven implements Roaming {

    private static final double CM = 100;
    /** How often the run says what it is doing, where it is asked to, in steps. */
    private static final int SAYS = 60;

    private final Source source;
    private final Optional<Keeping> keeping;
    private final Optional<Skies> skies;
    private final Controls controls;
    private final boolean says = Boolean.getBoolean("ride.log");
    private final Moving moving;
    private final Consumer<Rough> told;
    private final RideSound sound;
    private SetDown begins;
    /** Whether it is seen from outside whichever view it has, by a film's camera. */
    private boolean outside;
    private Timed laps;
    private Underway now;
    private Underway before;
    private Looking looking;
    private Looking looked;
    private Clock clock = Clock.START;
    private Optional<OnCard> seen = Optional.empty();
    private long step;

    /** From where it {@code begins}, told by {@code source} and its {@code controls}; each step told {@code told}. */
    RoughDriven(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies,
                final SetDown begins, final Controls controls, final Consumer<Rough> told) {
        this.source = source;
        this.keeping = keeping;
        this.skies = skies;
        this.begins = begins;
        this.controls = controls;
        this.laps = new Timed(begins.courses());
        this.now = begins.car().underway(begins.first());
        this.before = now;
        this.told = told;
        this.moving = new Moving(now.running().going().at(), now.running().going().heading());
        this.sound = new RideSound(begins.car().voices());
        this.looking = new Looking(begins.car());
        this.looked = looking;
    }

    @Override
    public void inTheWay(final Obstacles blocks) {
        // whatever is in its way is a solid of the scene, as what is under it is
    }

    @Override
    public double stepped(final double seconds) {
        final Clock.Ticked ticked = clock.advance(seconds);
        clock = ticked.clock();
        for (int done = 0; done < ticked.steps() && !over(); done++) {
            taken(controls.with(source.step(step + 1, ticked.steps() - done)));
        }
        return ticked.blend();
    }

    private void taken(final Step step) {
        final Tick tick = new Tick(this.step, Ridable.RATE);
        controls.other(step).ifPresent(this::changed);
        now = set(step.pressed());
        before = now;
        now = now.stepped(step, begins.around(), tick);
        laps = laps.stepped(before.it().nought(), now.it().nought(), tick.seconds());
        final Running running = now.running();
        sound.stepped(running, tick);
        looked = looking;
        looking = looking.stepped(now.looks(step), Clock.STEP);
        this.step++;
        moving.stepped(running.going().at(), running.going().heading(), Clock.STEP);
        skies.ifPresent(sky -> sky.stepped(Clock.STEP));
        told.accept(now.it());
        controls.told(now, looking.view(), laps);
        if (says && this.step % SAYS == 0) {
            System.out.println(String.format("%6.1f s  ", this.step * Clock.STEP) + now.logged());
        }
        kept(step);
    }

    /** It where {@code pressed} would have it set down; where it is, where nothing is asked. */
    private Underway set(final List<String> pressed) {
        if (pressed.contains("B") || pressed.contains("N")) {
            laps = laps.broken();
        }
        return pressed.contains("B") ? now.set(begins.first()) : pressed.contains("N") ? now.set(begins.nearest(now
                .it())) : pressed.contains("R") ? now.set(begins.upright(now.it())) : now;
    }

    /** {@code other} driven from now on, in this one's place and standing. */
    private void changed(final Driveable other) {
        begins = begins.of(other);
        // how long one took is not told of another
        laps = new Timed(begins.courses());
        now = other.underway(begins.instead(now.it()));
        sound.by(other.voices(), now.running());
        looking = looking.of(other);
    }

    /** The step kept, and checked against one kept before. */
    private void kept(final Step step) {
        final Spot at = now.running().going().at();
        final Where stood = new Where(at.across(), at.up(), at.along());
        keeping.ifPresent(kept -> kept.kept(this.step, step, stood));
        source.check(this.step).ifPresent(kept -> {
            if (!kept.equals(stood)) {
                throw new IllegalStateException("the replay has gone astray at step " + this.step + ": the car was at "
                        + stood + ", and the kept run has it at " + kept + "; a rule has changed since");
            }
        });
    }

    private Driveable car() {
        return now.hand().car();
    }

    private RoughShown shown(final double blend) {
        return now.shown(before, blend);
    }

    @Override
    public void gauged(final Gauges gauges) {
        sound.gauged(gauges);
    }

    @Override
    public boolean recording(final Path track) {
        return sound.recording(track);
    }

    @Override
    public void hushed(final boolean hushed) {
        sound.hushed(hushed);
    }

    @Override
    public void ended() {
        sound.ended();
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
        return shown(blend).middle().plus(new Vec3(0, car().looked() - now.it().build().middle().up() * CM, 0));
    }

    @Override
    public double yaw(final double blend) {
        return shown(blend).heading();
    }

    @Override
    public Camera camera(final double blend) {
        return now.hand().cameras().camera(looking.between(looked, blend), shown(blend), head(blend), begins.seen());
    }

    @Override
    public Vec3 foot(final double blend) {
        return shown(blend).at();
    }

    @Override
    public double large() {
        return whole().metres();
    }

    @Override
    public Vec3 middle(final double blend) {
        return shown(blend).middle().plus(new Vec3(0, whole().over(), 0));
    }

    private Large whole() {
        return new Large(car().sheet(), car().trailing().map(one -> one.it().sheet()), shown(1).fans());
    }

    @Override
    public void outside(final boolean from) {
        outside = from;
    }

    @Override
    public double under(final Vec3 eye) {
        return begins.seen().under(eye.x(), eye.z(), eye.y());
    }

    @Override
    public double tops(final Vec3 eye) {
        return begins.tops(eye.x(), eye.z(), eye.y());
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
        seen = Optional.of(new OnCard(card, laid));
        readied();
    }

    @Override
    public void readied() {
        seen.ifPresent(cars -> cars.ready(car()));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final double blend) {
        seen.ifPresent(one -> one.drawn(car(), pass, camera, shown(blend), outside ? View.BEHIND : looking
                .view()));
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
        now.read(pass, over, looking.view(), laps.shown(), high());
    }

    /** How high it is over what is under it, in metres; asked only of what flies. */
    private double high() {
        final Spot at = now.it().nought().times(CM);
        return !now.flies() ? 0 : Math.max(0, at.up() - begins.seen().under(at.across(), at.along(), at.up()
                + CM)) / CM;
    }

    /** What a picture reads of the drive as a value: the camera and all it asks of what lies below, asked now. */
    @Override
    public Optional<Pictured> pictured(final double blend) {
        return Optional.of(new RoughPicture(camera(blend), foot(blend), motion(), seen, car(), shown(blend),
                looking.view(), now, laps.shown(), high()));
    }

    @Override
    public void uncarded() {
        seen.ifPresent(OnCard::close);
        seen = Optional.empty();
    }

    /** The car at its last step. */
    Rough now() {
        return now.it();
    }
}
