package melons.innocent.demos.roads.ride;

import java.util.Map;
import melons.innocent.core.flying.Controls;
import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import melons.innocent.core.driving.Going;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Flying;
import melons.innocent.core.flying.Jets;
import melons.innocent.core.flying.Pistons;
import melons.innocent.core.flying.Switched;
import melons.innocent.core.flying.Turbines;
import melons.innocent.core.flying.Why;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Asked;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.step.Event;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.vehicles.driven.Generating;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * An aircraft flown, by the flying engine, told by whoever flies it ({@link AtControls}). It is set down and known to
 * the
 * map as what stands on wheels is, as if there were one at each end of what it stands on; no engine moves it by those.
 *
 * @param hand   it
 * @param stood  it as it was last set down, so
 * @param now    how it flies
 * @param flier  who flies it
 * @param why    what the engine that moves it worked out
 */
record Aloft(InHand hand, Rough stood, Flight now, AtControls flier, Why why) implements Underway {

    /** Faster than this on the ground, in metres a second, it is rolling. */
    private static final double ROLLS = 0.3;
    /** Slower than this, in turns a minute, its rotors stand. */
    private static final double STANDS = 2;
    private static final double CM = 100;

    /** What a step holds for as long as its engine is not to run. */
    static final String ENGINE_OFF = "ENGINE-OFF";
    /** And for as long as one of several is not, its number after it, the first nought; and how many there may be. */
    static final String ONE_OFF = "ENGINE-OFF-";
    private static final int MOST = 4;
    /** And for the first of them to fail as soon as it is off the ground, and from then on. */
    static final String LIFTING_OFF = "FAILS-LIFTING";
    /** And for as long as its tail rotor is no longer driven. */
    static final String TAIL_OFF = "TAIL-OFF";

    /** {@code craft} standing as {@code set}, its rotors stopped. */
    Aloft(final Aircraft craft, final Rough set) {
        this(new InHand(craft), set, craft.flight(set), craft.flier(set), Why.Unsaid.UNSAID);
    }

    @Override
    public Aloft stepped(final Step step, final Around around, final Tick tick) {
        final AtControls next = flier.stepped(step, now, around.lies(), Clock.STEP);
        final List<Event<Machine>> told = new ArrayList<>(next.tells());
        told.add(new Switched(!step.held().contains(ENGINE_OFF) && !next.shuts(), IntStream.range(0, MOST).filter(k ->
                step.held().contains(ONE_OFF + k) || k == 0 && step.held().contains(LIFTING_OFF) &&
                        fails()).boxed().toList(), !step.held().contains(TAIL_OFF)));
        final Flying flying = new Flying(new Explaining(true));
        final Flight bears = slung(step, around);
        final var gone = flying.simulated(bears.in(around.round(now.moves(), flying.asks(now.craft()), tick
                .seconds()), around.air(now.nought(), tick)).carrying(bears.slung().map(one -> one.in(around.beside(one
                        .moves(), one.asks(), tick.seconds())))), tick, told);
        return new Aloft(hand, stood, gone.state(), next, gone.why());
    }

    @Override
    public Aloft settling(final Around around, final Tick tick) {
        final Flying flying = new Flying(new Explaining(true));
        final var gone = flying.simulated(now.in(around.round(now.moves(), flying.asks(now.craft()), tick.seconds())),
                tick, shut());
        return new Aloft(hand, stood, gone.state(), flier, why);
    }

    /** Whether what is to fail as it lifts off does: it is off the ground, or it has failed already. */
    private boolean fails() {
        return !now.supply().runs(0) || !now.stands() && now.rolls().stream().noneMatch(wheel -> wheel.in() > 0);
    }

    /** All let go and nothing running. */
    private List<Event<Machine>> shut() {
        return List.of(new melons.innocent.core.flying.Asked(), new Controls(), new Switched(false, List.of(), true));
    }

    /** Its engines shut down, its rotors turn on until they stand. */
    @Override
    public Aloft left(final Tick tick) {
        if (now.rpm() < STANDS) {
            return this;
        }
        final var gone = new Flying(new Explaining(true)).simulated(now, tick, shut());
        return new Aloft(hand, stood, gone.state().held(now), flier, why);
    }

    /** It with what a step says is to hang under it, given that now if it was not before. */
    private Flight slung(final Step step, final Around around) {
        final Optional<Loaded> loaded = hand.car().hooks() ? new Loaded.Told(step.held()).loaded() : Optional.empty();
        if (loaded.isEmpty()) {
            return now.slung().isEmpty() ? now : now.carrying(Optional.empty());
        }
        return now.slung().filter(loaded.get()::is).isPresent() ? now : loaded.get().given(now, hand.car().sheet(),
                around.lies());
    }

    /** Set down, its battery and its tank are full again. */
    @Override
    public Aloft set(final Rough there) {
        final Aircraft craft = (Aircraft) hand.car();
        return new Aloft(hand, there, craft.flight(there), craft.flier(there), why);
    }

    /** What its rotors have their power from, in words. */
    private Fuelled fed() {
        return new Fuelled.Of(now.supply()).said();
    }

    private Rotored turning() {
        return switch (now.supply()) {
            case Generating generating -> new Generated(generating, now);
            case Turbines turbines -> new Shafted(turbines, now);
            case Pistons pistons -> new Cranked(pistons, now);
            case Jets jets -> new Streaming(jets, now);
            default -> throw new IllegalStateException("nothing turns its rotors: " + now.supply());
        };
    }

    @Override
    public Rough it() {
        return new Rough(stood.build(), now.moves(), stood.wheels(), 0, new Asked(), now.still(), now.gravity(), now
                .round(), Optional.empty());
    }

    @Override
    public Running running() {
        final Spot ahead = now.ahead();
        return new Running(new Going(now.nought().times(CM), Math.toDegrees(Math.atan2(ahead.across(), ahead.along())),
                now.moves().goes().length() * CM, 0), turning());
    }

    @Override
    public RoughShown shown(final Underway before, final double blend) {
        final Aloft was = before instanceof Aloft one ? one : this;
        final Aircraft craft = (Aircraft) hand.car();
        return new RoughShown.Aired(was.now, now, craft.wings(), craft.let(was.flier.open() + blend * (flier.open()
                - was.flier.open())), blend).shown();
    }

    @Override
    public boolean flies() {
        return true;
    }

    @Override
    public boolean brakes() {
        return false;
    }

    /** Without the arrows, which it flies by, and with what of a controller it does not. */
    @Override
    public Step looks(final Step step) {
        return new AirSticks(step).looks(Clock.STEP);
    }

    @Override
    public void read(final Pass pass, final Overlay.Over over, final View view, final Optional<Laps> laps,
                     final double high) {
        flier.read(pass, over, new AtControls.Seen(now, fed(), why, view, high));
    }

    @Override
    public Map<String, Wire> wires(final double high) {
        return flier.wires(new AtControls.Seen(now, fed(), why, View.BEHIND, high));
    }

    @Override
    public List<String> said() {
        return List.of(String.format(Locale.ROOT, "%.0f km/h, %+.1f m/s up", now.moves().goes().length() * 3.6, now
                .moves().goes().up()),
                String.format(Locale.ROOT, "Turned at %.0f rpm, ", now.rpm()) + fed().gives(now).strip(),
                now.stands() ? now.moves().goes().length() > ROLLS ? "On its wheels" : "Standing" : "Flying",
                        flier.said(), fed().engine(), fed().battery(), fed().petrol());
    }

    @Override
    public String logged() {
        final Spot at = now.nought();
        return String.format(Locale.ROOT, "at %.1f %.1f %.1f  %5.1f km/h  up %+5.1f m/s  leans %3.0f  rotors %4.0f rpm"
                + "  %s  %s; %s  %s; %s", at.across(), at.up(), at.along(), now.moves().goes().length() * 3.6,
                        now.moves() .goes().up(), Math.toDegrees(Math.acos(Math.clamp(now.over().up(), -1, 1))),
                                now.rpm(), fed().gives(now), fed().engine(), fed().battery(),
                                        why, flier.said());
    }
}
