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
import com.example.fxsuite.vulkan.flight.Chasing;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import melons.innocent.core.gauges.Gauges;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Moving;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Helped;
import melons.innocent.core.offroad.OffRoad;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Why;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;

/**
 * A car driven wherever its wheels take it, by the off-road engine, and the camera following it: stepped together in
 * the walks' fixed steps, each as its source tells it, kept and checked as any run is, and told from the keys
 * ({@link RoughKeys}). Before each step what is round the car is gathered for its engine, and nothing else is told it
 * of where it is: no road, no edge and no height.
 */
final class RoughDriven implements Roaming {

    /** How far down the camera looks to begin with; how far up or down its driver may look. */
    private static final double DOWN = 10;
    private static final double STEEPEST = 60;
    private static final double CM = 100;
    /** How often the run says what it is doing, where it is asked to, in steps. */
    private static final int SAYS = 60;

    private final Source source;
    private final Optional<Keeping> keeping;
    private final Optional<Skies> skies;
    private final Controls controls;
    private final OffRoad engine = new OffRoad(new Explaining(true), new Helped());
    private final boolean says = Boolean.getBoolean("ride.log");
    private final Moving moving;
    private final Consumer<Rough> told;
    private final RideSound sound;
    private SetDown begins;
    private InHand hand;
    private Rough now;
    private Rough before;
    private Running running;
    private Why why = Why.Unsaid.UNSAID;
    private RoughKeys keys = new RoughKeys();
    private Chasing chasing;
    private Chasing chased;
    private boolean own;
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
        this.hand = new InHand(begins.car());
        this.now = begins.first();
        this.before = now;
        this.running = new Running(now, begins.car().drive());
        this.told = told;
        this.moving = new Moving(running.going().at(), running.going().heading());
        this.sound = new RideSound(begins.car().voices());
        this.chasing = new Chasing(0, DOWN, begins.car().followed());
        this.chased = chasing;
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
        keys = keys.stepped(step, Clock.STEP, now, hand.steering(), hand.dares());
        final var next = engine.simulated(now.in(begins.around().of(now, tick.seconds())), tick, List.of(keys.asked(
                now)));
        now = next.state();
        why = next.why();
        running = running.stepped(now, tick.seconds());
        sound.stepped(running, tick);
        chased = chasing;
        chasing = chasing.stepped(looking(step), Clock.STEP);
        own = step.pressed().contains("V") != own;
        this.step++;
        moving.stepped(running.going().at(), running.going().heading(), Clock.STEP);
        skies.ifPresent(sky -> sky.stepped(Clock.STEP));
        told.accept(now);
        controls.told(now, running.drive());
        if (says && this.step % SAYS == 0) {
            System.out.println(said());
        }
        kept(step);
    }

    /** It where {@code pressed} would have it set down; where it is, where nothing is asked. */
    private Rough set(final List<String> pressed) {
        return pressed.contains("B") ? begins.first() : pressed.contains("N") ? begins.nearest(now) : pressed.contains(
                "R") ? begins.upright(now) : now;
    }

    /** {@code other} driven from now on, in this one's place and standing. */
    private void changed(final Driveable other) {
        begins = begins.of(other);
        hand = new InHand(other);
        now = begins.instead(now);
        keys = new RoughKeys();
        running = new Running(now, other.drive());
        sound.by(other.voices(), running);
        chasing = new Chasing(0, DOWN, other.followed());
    }

    /** The step kept, and checked against one kept before. */
    private void kept(final Step step) {
        final Spot at = running.going().at();
        final Where stood = new Where(at.across(), at.up(), at.along());
        keeping.ifPresent(kept -> kept.kept(this.step, step, stood));
        source.check(this.step).ifPresent(kept -> {
            if (!kept.equals(stood)) {
                throw new IllegalStateException("the replay has gone astray at step " + this.step + ": the car was at "
                        + stood + ", and the kept run has it at " + kept + "; a rule has changed since");
            }
        });
    }

    /** What it is doing, in a line. */
    private String said() {
        final Spot at = now.nought();
        return String.format("%6.1f s  at %.1f %.1f %.1f  %5.1f km/h (wheels %5.1f)  leans %3.0f  on %d wheels, tyres"
                + " %3.0f%%  %s", step * Clock.STEP, at.across(), at.up(), at.along(), now.speed() * 3.6, now.wheeling()
                * 3.6, Math.toDegrees(Math.acos(Math.clamp(now.over().up(), -1, 1))), now.standing(), 100 * now.wheels()
                .stream().mapToDouble(wheel -> wheel.hold().grip()).average().orElse(0), why);
    }

    /** What the camera is told of {@code step}: swung round by the arrows held; ahead again as its driver sits down. */
    private Step looking(final Step step) {
        final int circling = (step.held().contains("RIGHT") ? 1 : 0) - (step.held().contains("LEFT") ? 1 : 0);
        return new Step(step.held(), step.pressed(), step.turn(), step.tilt(), false, circling, step.scrolled(),
                step.behind() || step.pressed().contains("C") || step.pressed().contains("V"));
    }

    private RoughShown shown(final double blend) {
        return new RoughShown.Between(before, now, blend).shown();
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
        return shown(blend).middle().plus(new Vec3(0, hand.car().looked() - now.build().middle().up() * CM, 0));
    }

    @Override
    public double yaw(final double blend) {
        return shown(blend).heading();
    }

    @Override
    public Camera camera(final double blend) {
        final Chasing looked = chasing.between(chased, blend);
        final RoughShown it = shown(blend);
        return own ? hand.placing().seat(it, looked.round(), Math.clamp(looked.down() - DOWN, -STEEPEST, STEEPEST))
                : looked.camera(head(blend), it.heading(), begins.below());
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
        seen = Optional.of(new OnCard(card, laid));
        readied();
    }

    @Override
    public void readied() {
        seen.ifPresent(cars -> cars.ready(hand.car()));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final double blend) {
        seen.ifPresent(one -> one.drawn(hand.car(), pass, camera, shown(blend), own));
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
        new RoughReadout().drawn(pass, over, now, running.drive(), why);
    }

    /** What a picture reads of the drive as a value: the camera and all it asks of what lies below, asked now. */
    @Override
    public Optional<Pictured> pictured(final double blend) {
        return Optional.of(new RoughPicture(camera(blend), foot(blend), motion(), seen, hand.car(), shown(blend),
                own, now, running.drive(), why));
    }

    @Override
    public void uncarded() {
        seen.ifPresent(OnCard::close);
        seen = Optional.empty();
    }

    /** The car at its last step. */
    Rough now() {
        return now;
    }
}
