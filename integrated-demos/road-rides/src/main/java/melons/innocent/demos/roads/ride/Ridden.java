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
import melons.innocent.core.gauges.Gauges;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Moving;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.tick.Tick;
import melons.innocent.glm.voice.TwinVoice;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Tunings;
import melons.innocent.sound.device.Outlets;

/**
 * The motorcycle ridden on the road, and the camera following its rider, stepped together in the walks' fixed
 * steps, each as its source tells it, kept and checked as any run is: from the keys ({@link Keys}) anywhere on the
 * roads, or by the rider along its way ({@link Rolling}), its readout drawn over the picture; and drawn with its
 * rider on board ({@link Aboard}), put on the card between frames once it is made; and
 * heard, a step of its engine's sound to each step of the ride ({@link Sounding}), from the speakers, or written for
 * its film.
 *
 * <p>Its camera is the walks' and the flights' own ({@link Chasing}), stepped with the ride and drawn between its
 * last two steps as the machine is, so the two are always of one moment: behind the rider and a little above, looking
 * at its head, kept over the land below; swung round by the arrows held (Q and E being the gears here), put behind
 * again by C, tilted by the mouse, nearer or further by the wheel. V is the view from the rider's own eyes
 * ({@link Saddle}), the rider then drawn without its head.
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
    private final Below below;
    private final Saddle saddle;
    private Chasing chasing = new Chasing();
    private Chasing chased = chasing;
    private boolean own;
    private Clock clock = Clock.START;
    private Optional<Seen> seen = Optional.empty();
    private String where = "";
    private long step;
    private Optional<Path> track = Optional.empty();
    private Optional<Sounding> sounding = Optional.empty();
    /** Where its sound is gauged, once the walk tells it. */
    private Optional<Heard> heard = Optional.empty();

    /**
     * {@code riding} from {@code first}, told by {@code source}, with {@code aboard} on it, over {@code below}; each
     * step's machine told to {@code told}.
     */
    Ridden(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies, final Riding riding,
           final Aboard aboard, final Balanced first, final Consumer<Balanced> told, final Below below) {
        this.below = below;
        this.saddle = new Saddle(new Placing(riding.bike()), aboard);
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


    /** The rider put on the card, between frames: never while one is drawn, and never by a step. */
    @Override
    public void readied() {
        seen.ifPresent(bike -> bike.readied(aboard));
    }

    @Override
    public void gauged(final Gauges gauges) {
        heard = Optional.of(new Heard(gauges));
    }

    private void taken(final Step step) {
        before = now;
        final boolean rode = keys.self();
        keys = keys.stepped(step, Clock.STEP, now);
        final Tick tick = new Tick(this.step, Ridable.RATE);
        now = rolling.stepped(keys, keys.self() && !rode, tick);
        final Sounding sound = sounding();
        final long sounded = System.nanoTime();
        final Block block = sound.stepped(now, tick);
        heard.ifPresent(gauged -> gauged.fed(System.nanoTime() - sounded, sound, block));
        chased = chasing;
        chasing = chasing.stepped(looking(step), Clock.STEP);
        own = step.pressed().contains("V") != own;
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

    /**
     * What the camera is told of {@code step}: swung round by the arrows held, put behind by C, tilted by the mouse and
     * nearer or further by the wheel. Q and E are the ride's gears, and the mouse across turns nothing.
     */
    private Step looking(final Step step) {
        final int circling = (step.held().contains("RIGHT") ? 1 : 0) - (step.held().contains("LEFT") ? 1 : 0);
        return new Step(step.held(), step.pressed(), step.turn(), step.tilt(), false, circling, step.scrolled(),
                step.behind() || step.pressed().contains("C"));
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
        return saddle.head(shown(blend));
    }

    @Override
    public double yaw(final double blend) {
        return shown(blend).heading();
    }

    @Override
    public Camera camera(final double blend) {
        final Chasing looked = chasing.between(chased, blend);
        final Shown it = shown(blend);
        return own ? saddle.leaned(saddle.over(looked).own(saddle.eyes(it), it.heading()), it)
                : looked.camera(saddle.head(it), it.heading(), below);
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
        // from its own eyes the rider has no head, but its shadow by rays keeps one
        seen.ifPresent(bike -> bike.drawn(pass, camera, shown(blend), aboard, headless(pass.gathers())));
    }

    /** Whether the view is from the rider's own eyes. */
    boolean own() {
        return own;
    }

    /** Whether the rider is drawn without its head: from its own eyes, unless gathered for rays, for its shadow. */
    boolean headless(final boolean gathering) {
        return own && !gathering;
    }

    /** The machine at its last step. */
    Balanced now() {
        return now;
    }

    /** The machine at its step before the last. */
    Balanced before() {
        return before;
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
        readout.drawn(pass, over, now, where, rolling.self(), aboard.waits());
    }


    /** What a picture reads of the ride as a value: the camera and all it asks of what lies below, asked now. */
    @Override
    public Optional<Pictured> pictured(final double blend) {
        return Optional.of(new RiddenPicture(camera(blend), foot(blend), motion(), seen, shown(blend), aboard, own,
                readout, now, where, keys.self()));
    }

    @Override
    public void uncarded() {
        seen.ifPresent(Seen::close);
        seen = Optional.empty();
    }
}
