package melons.innocent.demos.roads.ride;

import java.util.Map;
import melons.innocent.core.onboard.Held;
import melons.innocent.core.onboard.Journey;
import melons.innocent.core.onboard.Lookout;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Onboard;
import melons.innocent.core.onboard.Phase;
import melons.innocent.core.onboard.Readings;
import melons.innocent.core.onboard.Route;
import melons.innocent.core.step.Event;

/**
 * An aeroplane's system on board, and whoever takes its stick from it: touched, by the keys or a controller, it is
 * flown by hand till its autopilot is given it again.
 *
 * @param onboard the system
 * @param keys    what the keys have come to
 * @param pad     whether it was a controller that touched it last
 * @param set     what its autopilot was set to, in the console or on its dashboard
 * @param ground  how high what it was begun over lies, in metres
 * @param strips  what there is to land on
 * @param ramp    what is let down behind, if it has that
 * @param flaps   how far its flaps are turned, all the way down, in degrees
 */
record Pilot(Onboard onboard, AirKeys keys, boolean pad, Settings set, double ground, Strips strips,
             Optional<Ramp> ramp, double flaps) implements AtControls {

    /**
     * What a step presses for the autopilot to have it: a key, and a controller's button; and having it, where there
     * are strips, to fly a whole flight.
     */
    static final String GIVEN = "P";
    static final String GIVES = "PAD-A";
    /** What a step holds where how much is done for whoever flies it by hand is chosen, its number after it. */
    static final String BY_HAND = "BY-HAND-";
    private static final double KMH = 3.6;

    /** It begun as {@code now}, over what lies so high, with those {@code strips} there. */
    Pilot(final Flight now, final double ground, final Strips strips) {
        this(new Onboard(now), new AirKeys(), false, new Settings(Set.of()), ground, strips, Optional.empty(),
                0);
    }

    /** Where there is nothing to land on. */
    Pilot(final Flight now, final double ground) {
        this(now, ground, new Strips());
    }

    /** The same, in one that has a ramp, shut. */
    Pilot ramped() {
        return new Pilot(onboard, keys, pad, set, ground, strips, Optional.of(new Ramp()), flaps);
    }

    /** The same, in one whose flaps are turned so many degrees. */
    Pilot flapped(final double degrees) {
        return new Pilot(onboard, keys, pad, set, ground, strips, ramp, degrees);
    }

    @Override
    public double open() {
        return ramp.map(Ramp::open).orElse(0.0);
    }

    @Override
    public Pilot stepped(final Step step, final Flight now, final Lookout lies, final double seconds) {
        final AirKeys typed = keys.stepped(step, seconds);
        final Moved sticks = new AirSticks(step).moved();
        final Moved moved = typed.moved().touched() ? typed.moved() : sticks;
        final boolean held = keys.touched(step);
        final boolean padded = !held && (pad || sticks.touched());
        final Readings reads = new Readings(now);
        final Settings next = set.next(step);
        final Optional<Route> route = route(next, reads).filter(any -> next.sent(set, onboard.by() == By.WHOLE)
                || again(step) || step.pressed().contains(PilotWires.FLIES));
        final Settings asked = route.isPresent() ? next.begun() : next;
        final boolean lets = step.pressed().contains(PilotWires.LETS);
        // on its wheels a dashboard only says what is to be held once it flies
        final boolean sets = asked.moved(set) && !(asked.worked() && reads.rolling() && onboard.by() != By.WHOLE);
        final Onboard told = told(route, asked, reads, given(step), sets);
        final boolean gives = !lets && (route.isPresent() || given(step) || sets);
        final By by = !gives && (lets || held || sticks.touched()) ? byHand(step, padded) : told.by();
        return new Pilot(told.stepped(by, moved, reads, seconds, asked.levered(told.of().speeds().stops())), typed,
                padded, asked, ground, strips, ramp.map(one -> one.stepped(step, now, seconds)), flaps);
    }

    /** What is on board, sent somewhere, set, or given back what flies it; else as it is. */
    private Onboard told(final Optional<Route> route, final Settings asked, final Readings reads, final boolean given,
                         final boolean sets) {
        if (route.isPresent()) {
            return onboard.sent(route.orElseThrow(), reads);
        }
        if (asked.eased(set) && onboard.by() == By.WHOLE) {
            return route(asked, reads).map(onboard::rerouted).orElse(onboard);
        }
        return sets ? onboard.set(asked.set(onboard.held(), set, ground, onboard.of()
                .flown().tops())) : given ? onboard.given(reads)
                : onboard;
    }

    /** From where it is to where that is set to; nothing, where there are no strips. */
    private Optional<Route> route(final Settings asked, final Readings reads) {
        return strips.route(reads.at(), asked.to(), ground + high(asked), asked.speed(onboard.of()
                .near()));
    }

    /** How high over where it was begun a whole flight goes: as is usual for it, unless that is set. */
    private double high(final Settings asked) {
        return Math.min(onboard.of().flown().tops(), asked.high(onboard.of().flown().levels()));
    }

    /** Where it is on its way to, or would be sent, going as {@code reads}. */
    Optional<Route> goes(final Readings reads) {
        return onboard.by() == By.WHOLE ? onboard.journey().map(Journey::route) : route(set, reads);
    }

    /** What it holds, going as {@code reads}; on its wheels, what a whole flight would. */
    Held held(final Readings reads) {
        return reads.rolling() && onboard.by() != By.WHOLE ? new Held(set.way(reads.heading()), ground + high(set),
                set.speed(onboard.of().near())) : onboard.held();
    }

    @Override
    public Map<String, Wire> wires(final Seen seen) {
        return new PilotWires(this, seen).wires();
    }

    /** The same, for someone to come to: what the console is set to by then was meant for another. */
    Pilot parked() {
        return new Pilot(onboard, keys, pad, new Settings(), ground, strips, ramp, flaps);
    }

    /** Whether the autopilot, or a flight that is over, is told once more to have it. */
    private boolean again(final Step step) {
        return (onboard.by() == By.ITSELF || onboard.by() == By.WHOLE && onboard.journey().orElseThrow().phase()
                == Phase.STANDS) && pressed(step);
    }

    private boolean pressed(final Step step) {
        return step.pressed().contains(GIVEN) || step.pressed().contains(GIVES);
    }

    private boolean given(final Step step) {
        return step.pressed().contains(PilotWires.HOLDS) || onboard.by() != By.ITSELF && onboard.by() != By.WHOLE
                && pressed(step);
    }

    private By byHand(final Step step, final boolean padded) {
        final int chosen = step.held().stream().filter(one -> one.startsWith(BY_HAND)).mapToInt(one -> Integer.parseInt(
                one.substring(BY_HAND.length()))).findFirst().orElse(padded ? 2 : 1);
        return By.values()[chosen];
    }

    @Override
    public List<Event<Machine>> tells() {
        return List.of(new Asked(), onboard.controls());
    }

    @Override
    public String said() {
        final String goes = String.format(Locale.ROOT, "heading %03.0f, %.0f m, %.0f km/h", degrees(onboard.held()
                .heading()), onboard.held().high() - ground, onboard.held().speed() * KMH);
        return switch (onboard.by()) {
            case ITSELF -> "Autopilot: " + goes;
            case HELPED -> "By hand, much helped: " + goes;
            case EASED -> "By hand, helped";
            case BARE -> "By hand, not helped";
            case WHOLE -> onboard.journey().orElseThrow().phase().said() + ", to " + onboard.journey().orElseThrow()
                    .route().to().called() + ": " + goes;
        };
    }

    /** Round to the right from the way along, from nought to 360. */
    private double degrees(final double radians) {
        return (Math.round(Math.toDegrees(radians)) % 360 + 360) % 360;
    }

    @Override
    public void read(final Pass pass, final Overlay.Over over, final Seen seen) {
        new WingReadout().drawn(pass, over, seen, this);
    }
}
