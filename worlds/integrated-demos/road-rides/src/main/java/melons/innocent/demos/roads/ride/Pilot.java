package melons.innocent.demos.roads.ride;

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
 * @param set     what its autopilot was set to in the console
 * @param ground  how high what it was begun over lies, in metres
 * @param strips  what there is to land on
 * @param ramp    what is let down behind, if it has that
 */
record Pilot(Onboard onboard, AirKeys keys, boolean pad, Settings set, double ground, Strips strips,
             Optional<Ramp> ramp) implements AtControls {

    /**
     * What a step presses for the autopilot to have it: a key, and a controller's button; and having it, where there
     * are strips, to fly a whole flight.
     */
    static final String GIVEN = "P";
    static final String GIVES = "PAD-A";
    /** What a step holds where how much is done for whoever flies it by hand is chosen, its number after it. */
    static final String BY_HAND = "BY-HAND-";
    private static final double KMH = 3.6;

    /** How high over where it was begun a whole flight goes, in metres, unless that is set. */
    private static final double HIGH = 300;

    /** It begun as {@code now}, over what lies so high, with those {@code strips} there. */
    Pilot(final Flight now, final double ground, final Strips strips) {
        this(new Onboard(now), new AirKeys(), false, new Settings(Set.of()), ground, strips, Optional.empty());
    }

    /** Where there is nothing to land on. */
    Pilot(final Flight now, final double ground) {
        this(now, ground, new Strips());
    }

    /** The same, in one that has a ramp, shut. */
    Pilot ramped() {
        return new Pilot(onboard, keys, pad, set, ground, strips, Optional.of(new Ramp()));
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
        final Settings asked = new Settings(step.held());
        final Optional<Route> route = route(asked, reads).filter(any -> asked.sent(set) || again(step));
        final Onboard told = told(route, asked, reads, given(step));
        final boolean gives = route.isPresent() || given(step) || asked.moved(set);
        final By by = !gives && (held || sticks.touched()) ? byHand(step, padded) : told.by();
        return new Pilot(told.stepped(by, moved, reads, seconds), typed, padded, asked, ground, strips,
                ramp.map(one -> one.stepped(step, now, seconds)));
    }

    /** What is on board, sent somewhere, set, or given back what flies it; else as it is. */
    private Onboard told(final Optional<Route> route, final Settings asked, final Readings reads, final boolean given) {
        if (route.isPresent()) {
            return onboard.sent(route.orElseThrow(), reads);
        }
        if (asked.eased(set) && onboard.by() == By.WHOLE) {
            return route(asked, reads).map(onboard::rerouted).orElse(onboard);
        }
        return asked.moved(set) ? onboard.set(asked.set(onboard.held(), set, ground)) : given ? onboard.given(reads)
                : onboard;
    }

    /** From where it is to where that is set to; nothing, where there are no strips. */
    private Optional<Route> route(final Settings asked, final Readings reads) {
        return strips.route(reads.at(), asked.to(), ground + asked.high(HIGH), asked.speed(onboard.of()
                .near()));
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
        return onboard.by() != By.ITSELF && onboard.by() != By.WHOLE && pressed(step);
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
