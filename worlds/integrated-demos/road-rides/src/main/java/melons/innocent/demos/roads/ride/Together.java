package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Pointing;
import java.util.function.UnaryOperator;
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
import java.util.Set;
import melons.innocent.core.gauges.Gauges;
import melons.innocent.core.motion.Motion;

/**
 * A run of several in one: a figure and machines it may take and leave, all of them stepped together in the walks'
 * fixed steps, kept, checked and ended as one run. One of them is in hand at a step and is told the step's keys: the
 * figure on foot or on its jets, or the machine it is in. Every machine not in hand is told its brakes are held while
 * it still goes, and once at a stand is held where it is, not stepped at all until it is taken again; the figure in
 * a machine is not stepped, and not drawn.
 *
 * <p>T takes and leaves: on foot, with machines at hand, the nearest
 * is taken, and the same keys go on to ride or drive it; in it, going slowly enough, the figure is set down
 * on its left, facing as it faces, and is in hand again; faster, T does nothing, and the hint over the picture says
 * why for a while. T reaches nothing else of what is in hand, so the motorcycle's own rider is not to be had here.
 * Which is in
 * hand follows from the run's steps alone, so a run kept is played again the same.
 *
 * <p>Everything is drawn always, each machine where it stands, the motorcycle with its rider only while it is ridden;
 * the camera, the readout and the motion are those of what is in hand, and only that is heard; a film of it is
 * silent. Nothing of it is handed to a picture as a value, so a picture holds the run still while it reads it.
 */
final class Together implements Roaming {

    /** Under how fast, in centimetres a second, a machine nobody is in is taken to stand, and is held still. */
    private static final double STILL = 1;
    /** How far over where it is set down the figure is dropped from, in centimetres. */
    private static final double DROPPED = 60;
    /** Nobody in any machine: the figure is in hand. */
    private static final int AFOOT = -1;

    private final Source source;
    private final Kept kept;
    private final Optional<Skies> skies;
    private final Relay relay;
    private final Pedestrian figure;
    private final List<Mount> mounts;
    private final Parked parked;
    /** What a step is made of what the console asks. */
    private final UnaryOperator<Step> asked;
    /** The controller's button that takes and leaves. */
    private static final String BOARDS = "PAD-BACK";
    /** What each machine not in hand is told: its brakes held, and nothing else. */
    private final Step braked = new Step(Set.of("S", "SPACE"), List.of(), 0, 0, false, 0, 0, false);
    private Clock clock = Clock.START;
    private long step;
    private int held = AFOOT;
    /** Whether the run is filmed: a film of it is silent, so nothing of it is heard, from the speakers either. */
    private boolean filmed;
    /** The step at which T was last asked in vain; for so many after it, it is said why. */
    private long refused = -SAYS;
    private static final long SAYS = 300;

    /**
     * {@code figure} and {@code mounts}, each told its steps by {@code relay}, the whole told by {@code source}; a
     * machine that stands is in the figure's way and the others', by {@code parked}.
     */
    Together(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies, final Relay relay,
             final Pedestrian figure, final List<Mount> mounts, final Parked parked) {
        this(source, keeping, skies, relay, figure, mounts, parked, step -> step);
    }

    /** The same, each step made by {@code asked} of what else is asked than by its source, before it is kept. */
    Together(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies, final Relay relay,
             final Pedestrian figure, final List<Mount> mounts, final Parked parked,
             final UnaryOperator<Step> asked) {
        this.asked = asked;
        this.source = source;
        this.kept = new Kept(source, keeping);
        this.skies = skies;
        this.relay = relay;
        this.figure = figure;
        this.mounts = List.copyOf(mounts);
        this.mounts.forEach(mount -> mount.held(false, false));
        this.parked = parked;
        parked();
    }

    @Override
    public double stepped(final double seconds) {
        final Clock.Ticked ticked = clock.advance(seconds);
        clock = ticked.clock();
        for (int done = 0; done < ticked.steps() && !over(); done++) {
            taken(asked.apply(boarding(source.step(step + 1, ticked.steps() - done))));
        }
        return ticked.blend();
    }

    /** {@code step} with the controller's button that takes and leaves as the key that does. */
    private Step boarding(final Step step) {
        return step.pressed().contains(BOARDS) ? step.with(step.held(), step.pressed().stream().map(key -> key.equals(
                BOARDS) ? "T" : key).toList()) : step;
    }

    private void taken(final Step told) {
        if (told.pressed().contains("T")) {
            turned();
        }
        final Step handed = told.with(told.held(), told.pressed().stream().filter(key -> !key.equals("T")).toList());
        for (int each = 0; each < mounts.size(); each++) {
            // one at a stand that nobody is in is held where it is: stepped, the motorcycle creeps on at rest
            if (each == held || mounts.get(each).speed() > STILL) {
                relay.next(each == held ? handed : braked);
                mounts.get(each).roaming().stepped(Clock.STEP);
            } else {
                mounts.get(each).rests();
            }
        }
        parked();
        if (held == AFOOT) {
            relay.next(new Padded(handed).keyed());
            figure.flown().stepped(Clock.STEP);
        }
        step++;
        skies.ifPresent(sky -> sky.stepped(Clock.STEP));
        final Vec3 at = held == AFOOT ? figure.feet() : mounts.get(held).at();
        kept.step(step, told, new Where(at.x(), at.y(), at.z()), "what was in hand");
    }

    /** Each machine in the scene where it stands, but for the one in hand and any that still goes. */
    private void parked() {
        for (int each = 0; each < mounts.size(); each++) {
            parked.told(mounts.get(each), each != held && mounts.get(each).speed() <= STILL);
        }
    }

    /** T: the nearest machine within reach taken, or the one in hand left, where it goes slowly enough. */
    private void turned() {
        if (held == AFOOT) {
            held = within();
            if (held != AFOOT) {
                mounts.get(held).held(true, !filmed);
                // no longer in its own way
                parked();
            }
            return;
        }
        final Mount in = mounts.get(held);
        if (!in.keeps().isEmpty()) {
            refused = step;
            return;
        }
        figure.setDown(in.beside(DROPPED), in.heading());
        in.held(false, false);
        held = AFOOT;
        // a step with nothing told, so that the figure is drawn between two steps where it is set down
        relay.next(new Step());
        figure.flown().stepped(Clock.STEP);
    }

    /** The machine nearest the figure's feet within reach of them, by its number; none, {@code AFOOT}. */
    private int within() {
        final Vec3 feet = figure.feet();
        int nearest = AFOOT;
        double least = Double.POSITIVE_INFINITY;
        for (int each = 0; each < mounts.size(); each++) {
            final double off = mounts.get(each).off(feet);
            if (off < least) {
                least = off;
                nearest = each;
            }
        }
        return nearest;
    }

    /** What is in hand: the figure's name, or the machine's. */
    String inHand() {
        return held == AFOOT ? "the figure" : mounts.get(held).name();
    }

    /** The figure. */
    Pedestrian figure() {
        return figure;
    }

    /** The machines, in their order. */
    List<Mount> mounts() {
        return mounts;
    }

    private Roaming hand() {
        return held == AFOOT ? figure.flown() : mounts.get(held).roaming();
    }

    /** What T does now, in a line low in the middle of the picture: nothing, where it does nothing on foot. */
    String hint() {
        if (held == AFOOT) {
            final int near = within();
            return near == AFOOT ? "" : "[T] TAKE " + mounts.get(near).name();
        }
        final String keeps = mounts.get(held).keeps();
        return keeps.isEmpty() ? "[T] GET OUT" : step - refused < SAYS ? keeps : "";
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
        hand().overlaid(pass, over, blend);
        new Hint(hint()).drawn(pass, over);
    }

    @Override
    public void inTheWay(final Obstacles blocks) {
        figure.flown().inTheWay(blocks);
        mounts.forEach(mount -> mount.roaming().inTheWay(blocks));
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
        return hand().head(blend);
    }

    @Override
    public double yaw(final double blend) {
        return hand().yaw(blend);
    }

    @Override
    public double tilt(final double blend) {
        return hand().tilt(blend);
    }

    @Override
    public void steadied(final boolean steady) {
        figure.flown().steadied(steady);
    }

    @Override
    public Camera camera(final double blend) {
        return hand().camera(blend);
    }

    @Override
    public Vec3 foot(final double blend) {
        return hand().foot(blend);
    }

    @Override
    public List<Courier.Placed> figures(final double blend) {
        return held == AFOOT ? figure.flown().figures(blend) : List.of();
    }

    @Override
    public List<Courier.Placed> seen(final double blend) {
        return held == AFOOT ? figure.flown().seen(blend) : List.of();
    }

    @Override
    public void outside(final boolean outside) {
        figure.flown().outside(outside);
        mounts.forEach(mount -> mount.roaming().outside(outside));
    }

    @Override
    public Vec3 middle(final double blend) {
        return hand().middle(blend);
    }

    @Override
    public double large() {
        return hand().large();
    }

    @Override
    public double under(final Vec3 eye) {
        return hand().under(eye);
    }

    @Override
    public void stopped(final Optional<Pointing> by) {
        hand().stopped(by);
    }

    /** Whatever is in hand, the console is the machines' too. */
    @Override
    public boolean waits() {
        return mounts.stream().anyMatch(mount -> mount.roaming().waits());
    }

    @Override
    public double tops(final Vec3 eye) {
        return hand().tops(eye);
    }

    @Override
    public Optional<Motion> motion() {
        return hand().motion();
    }

    @Override
    public void carded(final Card card, final Laid laid) {
        figure.flown().carded(card, laid);
        mounts.forEach(mount -> mount.roaming().carded(card, laid));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final double blend) {
        // nothing that writes over may follow what is seen through: the figure first, a road's car, which draws its
        // glass with itself, after what does not, and the others' glass last. A road's saloon is the last of its cars.
        if (held == AFOOT) {
            figure.flown().drawn(pass, camera, blend);
        }
        mounts.forEach(mount -> mount.drawn(pass, camera, blend));
        mounts.forEach(mount -> mount.seenThrough(pass, camera, blend));
    }

    @Override
    public void readied() {
        figure.flown().readied();
        mounts.forEach(mount -> mount.roaming().readied());
    }

    @Override
    public void gauged(final Gauges gauges) {
        mounts.forEach(mount -> mount.roaming().gauged(gauges));
    }

    @Override
    public void hushed(final boolean hushed) {
        mounts.forEach(mount -> mount.roaming().hushed(hushed));
    }

    /** Filmed, it is not heard at all: its machines' sounds are one at a time, and a film's track is one throughout. */
    @Override
    public boolean recording(final Path track) {
        filmed = true;
        return false;
    }

    @Override
    public void ended() {
        mounts.forEach(mount -> mount.roaming().ended());
    }

    @Override
    public void uncarded() {
        mounts.forEach(mount -> mount.roaming().uncarded());
        figure.flown().uncarded();
    }
}
