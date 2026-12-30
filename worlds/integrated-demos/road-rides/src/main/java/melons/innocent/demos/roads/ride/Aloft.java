package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import melons.innocent.core.driving.Going;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Flying;
import melons.innocent.core.flying.Supply;
import melons.innocent.core.flying.Switched;
import melons.innocent.core.flying.Turbines;
import melons.innocent.core.flying.Why;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Asked;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.vehicles.driven.Generating;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * An aircraft flown, by the flying engine, told from the keys ({@link AirKeys}). It is set down and known to the map as
 * what stands on wheels is, as if there were one at each end of what it stands on; no engine moves it by those.
 *
 * @param hand   it
 * @param stood  it as it was last set down, so
 * @param now    how it flies
 * @param keys   what the keys have come to
 * @param why    what the engine that moves it worked out
 */
record Aloft(InHand hand, Rough stood, Flight now, AirKeys keys, Why why) implements Underway {

    private static final double CM = 100;
    private static final Set<String> ARROWS = Set.of("UP", "DOWN", "LEFT", "RIGHT");

    /** What a step holds for as long as its engine is not to run. */
    static final String ENGINE_OFF = "ENGINE-OFF";

    /** {@code craft} standing as {@code set}, its rotors stopped. */
    Aloft(final Aircraft craft, final Rough set) {
        this(new InHand(craft), set, craft.flight(set), new AirKeys(), Why.Unsaid.UNSAID);
    }

    @Override
    public Aloft stepped(final Step step, final Around around, final Tick tick) {
        final AirKeys next = keys.stepped(step, Clock.STEP);
        final Flying flying = new Flying(new Explaining(true));
        final var gone = flying.simulated(now.in(around.round(now.moves(), flying.asks(now.craft().reach()), tick
                .seconds())), tick, List.of(next.asked(), new Switched(!step.held().contains(ENGINE_OFF))));
        return new Aloft(hand, stood, gone.state(), next, gone.why());
    }

    /** Set down, its battery and its tank are full again. */
    @Override
    public Aloft set(final Rough there) {
        return new Aloft(hand, there, now.set(there.moves(), full(), there.gravity(), there.round()), new AirKeys(),
                why);
    }

    private Supply full() {
        return switch (now.supply()) {
            case Generating generating -> new Generating(generating.motor(), generating.by());
            case Turbines turbines -> new Turbines(turbines.by());
            default -> now.supply();
        };
    }

    /** What its rotors have their power from, in words. */
    private Fuelled fed() {
        return new Fuelled.Of(now.supply()).said();
    }

    private Rotored turning() {
        return switch (now.supply()) {
            case Generating generating -> new Generated(generating, now);
            case Turbines turbines -> new Shafted(turbines, now);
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
        return new RoughShown.Aired(before instanceof Aloft one ? one.now : now, now, blend).shown();
    }

    @Override
    public boolean flies() {
        return true;
    }

    @Override
    public boolean brakes() {
        return false;
    }

    /** Without the arrows, which it flies by. */
    @Override
    public Step looks(final Step step) {
        return new Step(step.held().stream().filter(key -> !ARROWS.contains(key)).collect(Collectors.toSet()), step
                .pressed(), step.turn(), step.tilt(), step.flies(), 0, step.scrolled(), step.behind());
    }

    @Override
    public void read(final Pass pass, final Overlay.Over over, final View view, final Optional<Laps> laps,
                     final double high) {
        new FlightReadout().drawn(pass, over, now, fed(), why, view, high);
    }

    @Override
    public List<String> said() {
        return List.of(String.format(Locale.ROOT, "%.0f km/h, %+.1f m/s up", now.moves().goes().length() * 3.6, now
                .moves().goes().up()),
                String.format(Locale.ROOT, "Rotors at %.0f rpm, taking %.0f of %.0f kW", now.rpm(), now.watts() / 1_000,
                        now.craft().watts() / 1_000),
                now.stands() ? "Standing" : "Flying", fed().engine(), fed().battery(), fed().petrol());
    }

    @Override
    public String logged() {
        final Spot at = now.nought();
        return String.format(Locale.ROOT, "at %.1f %.1f %.1f  %5.1f km/h  up %+5.1f m/s  leans %3.0f  rotors %4.0f rpm"
                + "  %3.0f kW  %s; %s  %s", at.across(), at.up(), at.along(), now.moves().goes().length() * 3.6,
                        now.moves() .goes().up(), Math.toDegrees(Math.acos(Math.clamp(now.over().up(), -1, 1))),
                                now.rpm(), now .watts() / 1_000, fed().engine(), fed().battery(),
                                        why);
    }
}
