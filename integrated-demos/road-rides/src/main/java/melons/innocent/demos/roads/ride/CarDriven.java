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
import com.example.fxsuite.vulkan.flight.Below;
import com.example.fxsuite.vulkan.flight.Chasing;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import melons.innocent.core.driving.four.Grip;
import melons.innocent.core.gauges.Gauges;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.driving.four.Why;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Moving;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;

/**
 * The GLM car driven on the road by the car's engine ({@link Grip}), and the camera following it, stepped together in
 * the walks' fixed steps, each as its source tells it, kept and checked as any run is: from the keys ({@link CarKeys}),
 * along the road's line, kept within its edges; its readout drawn over the picture ({@link CarReadout}); and heard, a
 * step of its engine's sound to each step of the drive ({@link RideSound}): its V6, and its turbocharger where it has
 * one, from the speakers, or written for its film.
 *
 * <p>Its camera is the walks' and the ride's own ({@link Chasing}), stepped with the drive and drawn between its last
 * two steps as the car is: behind the car and above it, looking at its roof; swung round by the arrows held, put
 * behind again by C, tilted by the mouse, nearer or further by the wheel. V is the view from the driver's seat.
 */
final class CarDriven implements Roaming {

    /** How high over the road the camera looks; how far behind it begins. */
    private static final double LOOK = 165;
    private static final double BEHIND = 1_100;
    private static final double DOWN = 10;
    /** How far up or down its driver may look from the way the car points, in degrees. */
    private static final double STEEPEST = 60;

    private final Source source;
    private final Optional<Keeping> keeping;
    private final Optional<Skies> skies;
    private final CarRiding riding;
    private final Grip engine = new Grip(new Explaining(true));
    private final CarReadout readout = new CarReadout();
    private final Moving moving;
    private final Consumer<Gripped> told;
    private final Below below;
    private final RideSound sound;
    private Gripped now;
    private Gripped before;
    private Why why = Why.Unsaid.UNSAID;
    private CarKeys keys = new CarKeys();
    private Chasing chasing = new Chasing(0, DOWN, BEHIND);
    private Chasing chased = chasing;
    private boolean own;
    private Clock clock = Clock.START;
    private Optional<CarSeen> seen = Optional.empty();
    private String where;
    private long step;

    /** {@code riding} from {@code first}, told by {@code source}, over {@code below}; each step told {@code told}. */
    CarDriven(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies,
              final CarRiding riding, final Gripped first, final Consumer<Gripped> told, final Below below) {
        this.source = source;
        this.keeping = keeping;
        this.skies = skies;
        this.riding = riding;
        this.now = first;
        this.before = first;
        this.told = told;
        this.below = below;
        this.moving = new Moving(first.going().at(), first.going().heading());
        this.where = riding.at(first);
        this.sound = new RideSound(new Voices(riding.car()));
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
        return ticked.blend();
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

    private void taken(final Step step) {
        before = now;
        keys = keys.stepped(step, Clock.STEP, now);
        final Gripped set = keys.recovers() ? now.recovered() : now;
        final Tick tick = new Tick(this.step, Ridable.RATE);
        final Explained<?, Gripped, Why> next = engine.simulated(set, tick, List.of(keys.told()));
        now = next.state();
        sound.stepped(now, tick);
        why = next.why();
        chased = chasing;
        chasing = chasing.stepped(looking(step), Clock.STEP);
        own = step.pressed().contains("V") != own;
        this.step++;
        moving.stepped(now.going().at(), now.going().heading(), Clock.STEP);
        skies.ifPresent(sky -> sky.stepped(Clock.STEP));
        if (this.step % Ridable.RATE == 0) {
            where = riding.at(now);
        }
        told.accept(now);
        final Spot at = now.going().at();
        final Where stood = new Where(at.across(), at.up(), at.along());
        keeping.ifPresent(kept -> kept.kept(this.step, step, stood));
        source.check(this.step).ifPresent(kept -> {
            if (!kept.equals(stood)) {
                throw new IllegalStateException("the replay has gone astray at step " + this.step + ": the car was at "
                        + stood + ", and the kept run has it at " + kept + "; a rule has changed since");
            }
        });
    }

    /** What the camera is told of {@code step}: swung round by the arrows held, Q and E being the gears here. */
    private Step looking(final Step step) {
        final int circling = (step.held().contains("RIGHT") ? 1 : 0) - (step.held().contains("LEFT") ? 1 : 0);
        return new Step(step.held(), step.pressed(), step.turn(), step.tilt(), false, circling, step.scrolled(),
                step.behind() || step.pressed().contains("C"));
    }

    private CarShown shown(final double blend) {
        return new CarBlended(before, now).shown(blend);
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
        return shown(blend).at().plus(new Vec3(0, LOOK, 0));
    }

    @Override
    public double yaw(final double blend) {
        return shown(blend).heading();
    }

    @Override
    public Camera camera(final double blend) {
        final Chasing looked = chasing.between(chased, blend);
        final CarShown it = shown(blend);
        return own ? new CarPlacing(riding.car()).seat(it, Math.clamp(looked.down() - DOWN, -STEEPEST, STEEPEST))
                : looked.camera(it.at().plus(new Vec3(0, LOOK, 0)), it.heading(), below);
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
        seen = Optional.of(new CarSeen(riding.car(), card, laid));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final double blend) {
        seen.ifPresent(car -> car.drawn(pass, camera, shown(blend)));
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
        readout.drawn(pass, over, now, why, where);
    }

    /** The car at its last step. */
    Gripped now() {
        return now;
    }

    /** Whether anyone drives it from now on, which draws nobody in it; and whether it is heard. */
    void held(final boolean driven, final boolean heard) {
        sound.heard(heard);
    }

    /** What a picture reads of the drive as a value: the camera and all it asks of what lies below, asked now. */
    @Override
    public Optional<Pictured> pictured(final double blend) {
        return Optional.of(new CarPicture(camera(blend), foot(blend), motion(), seen, shown(blend), readout, now, why,
                where));
    }

    @Override
    public void uncarded() {
        seen.ifPresent(CarSeen::close);
        seen = Optional.empty();
    }
}
