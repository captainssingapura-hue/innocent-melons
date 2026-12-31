package melons.innocent.demos.roads.ride;

import java.util.Set;
import java.util.Map;
import melons.innocent.core.onboard.Leg;
import melons.innocent.core.onboard.Lookout;
import melons.innocent.core.motion.Spot;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Pass;
import melons.innocent.core.step.Event;
import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Helped;
import melons.innocent.core.flying.Hooked;
import melons.innocent.core.driving.Machine;

/**
 * Who flies an aircraft: whoever touched what they fly it by last, the keys or a controller. Either takes it from the
 * other as soon as it is touched; let go, it is still theirs.
 *
 * @param keys   what the keys have come to
 * @param sticks what the controller asks
 * @param pad    whether it is flown by that
 * @param helped how much is done for whoever flies it
 * @param begun  where it was set down
 * @param strips the strips there are there
 * @param hop    how it flies by itself, while it does
 * @param now    how it goes
 * @param hook   what its hook is told, if anything
 * @param set    what is set for it, in the console or on its dashboard
 */
record Flier(AirKeys keys, Asked sticks, boolean pad, Helped helped, Spot begun, Strips strips, Optional<Hop> hop,
             Optional<Flight> now, Optional<Hooked> hook, Settings set) implements AtControls {

    /** What a step holds pressed for its hook to take what is there, or to let it go. */
    static final String HOOK = "H";
    static final String HOOKS = "PAD-LEFT_STICK";

    /** By the keys, none held; set down where it was {@code begun}, among {@code strips}. */
    Flier(final Spot begun, final Strips strips) {
        this(new AirKeys(), new Asked(), false, new Helped(), begun, strips, Optional.empty(), Optional.empty(),
                Optional.empty(), new Settings(Set.of()));
    }

    /** Where there are none. */
    Flier() {
        this(new Spot(0, 0, 0), new Strips());
    }

    @Override
    public Flier stepped(final Step step, final Flight flying, final Lookout lies, final double seconds) {
        final Asked asks = new AirSticks(step).asked();
        final boolean typed = keys.touched(step);
        final boolean padded = !typed && (pad || !asks.equals(new Asked()));
        final boolean taken = typed || !asks.equals(new Asked());
        final Settings asked = set.next(step);
        final Step told = asked.on(step);
        final Optional<Hop> flies = (taken || step.pressed().contains(PilotWires.LETS) ? Optional.<Hop>empty() : sent(
                told, asked, flying)).map(one -> one.stepped(flying, lies, seconds));
        return new Flier(keys.stepped(step, seconds), asks, padded, flies.isPresent() ? new Helped() : new Help(told)
                .helped(padded), begun, strips, flies, Optional.ofNullable(flying), hooked(step, flying, flies), asked);
    }

    /** How it flies by itself after a step: told to, sent somewhere, down where it is, or as before. */
    private Optional<Hop> sent(final Step step, final Settings asked, final Flight flying) {
        final List<String> pressed = step.pressed();
        final boolean goes = hop.filter(one -> !one.over()).isPresent();
        if (pressed.contains(FlierWires.LANDS)) {
            // standing, it is down already
            return flying.stands() ? hop : Optional.of(new Hop(step, flying, begun, strips).down(flying));
        }
        if (pressed.contains(PilotWires.FLIES) || goes && asked.just(Settings.HEADING, Settings.TO, Hop.FAR)) {
            return Optional.of(new Hop(step, flying, begun, strips));
        }
        if (goes && asked.just(Settings.HEIGHT, Settings.SPEED)) {
            return hop.map(one -> one.eased(new Hop(step, flying, begun, strips)));
        }
        return pressed.contains(Pilot.GIVEN) || pressed.contains(Pilot.GIVES) ? Optional.of(given(step, flying)) : hop;
    }

    @Override
    public Map<String, Wire> wires(final Seen seen) {
        return new FlierWires(this, seen).wires();
    }

    /** Its hook told by whoever flies it to take what is there, or to let go. */
    private Optional<Hooked> hooked(final Step step, final Flight flying, final Optional<Hop> flies) {
        final boolean told = step.pressed().contains(HOOK) || step.pressed().contains(HOOKS);
        return flies.filter(Hop::lets).map(one -> new Hooked(false)).or(() -> Optional.ofNullable(flying).filter(one ->
                told).flatMap(Flight::slung).map(one -> new Hooked(!one.on())));
    }

    /** It told to fly by itself: sent somewhere, or on its way already, down where it is. */
    private Hop given(final Step step, final Flight flying) {
        return hop.filter(one -> !one.over()).map(one -> one.down(flying)).orElseGet(() -> new Hop(step, flying, begun,
                strips));
    }

    @Override
    public List<Event<Machine>> tells() {
        return Stream.<Event<Machine>>concat(Stream.of(asked(), helped), hook.stream()).toList();
    }

    /** With no tail rotor it is turned round by its engines, however it is flown: gliding, nothing turns it. */
    @Override
    public boolean shuts() {
        return hop.map(one -> one.trip().leg()).filter(leg -> leg == Leg.GLIDES || leg == Leg.STANDS).isPresent()
                && now.filter(one -> !one.craft().whole()).isPresent();
    }

    Asked asked() {
        return hop.map(Hop::asks).orElseGet(() -> pad ? sticks : keys.asked());
    }

    @Override
    public void read(final Pass pass, final Overlay.Over over, final Seen seen) {
        new FlightReadout().drawn(pass, over, seen.now(), seen.fed(), seen.why(), seen.view(), seen.high(), pad,
                hop.map(one -> one.said(seen.now())).orElse(""));
    }

    @Override
    public String said() {
        return hop.flatMap(one -> now.map(one::said)).orElse(pad ? "Flown by the controller" : "Flown by the keys");
    }
}
