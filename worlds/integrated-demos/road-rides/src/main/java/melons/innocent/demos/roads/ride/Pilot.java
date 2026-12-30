package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.device.Pass;
import melons.innocent.core.step.Event;
import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Onboard;
import melons.innocent.core.onboard.Readings;

/**
 * An aeroplane's system on board, and whoever takes its stick from it: touched, by the keys or a controller, it is
 * flown by hand till its autopilot is given it again.
 *
 * @param onboard the system
 * @param keys    what the keys have come to
 * @param pad     whether it was a controller that touched it last
 * @param set     what its autopilot was set to in the console
 * @param ground  how high what it was begun over lies, in metres
 */
record Pilot(Onboard onboard, AirKeys keys, boolean pad, Settings set, double ground) implements AtControls {

    /** What a step presses for the autopilot to have it: a key, and a controller's button. */
    static final String GIVEN = "P";
    static final String GIVES = "PAD-A";
    /** What a step holds where how much is done for whoever flies it by hand is chosen, its number after it. */
    static final String BY_HAND = "BY-HAND-";
    private static final double KMH = 3.6;

    /** It begun as {@code now}, over what lies so high. */
    Pilot(final Flight now, final double ground) {
        this(new Onboard(now), new AirKeys(), false, new Settings(Set.of()), ground);
    }

    @Override
    public Pilot stepped(final Step step, final Flight now, final double seconds) {
        final AirKeys typed = keys.stepped(step, seconds);
        final Moved sticks = new AirSticks(step).moved();
        final Moved moved = typed.moved().touched() ? typed.moved() : sticks;
        final boolean held = keys.touched(step);
        final boolean padded = !held && (pad || sticks.touched());
        final Readings reads = new Readings(now);
        final Settings asked = new Settings(step.held());
        final boolean gives = given(step) || asked.moved(set);
        final Onboard told = asked.moved(set) ? onboard.set(asked.set(onboard.held(), set, ground)) : gives ? onboard
                .given(reads) : onboard;
        final By by = !gives && (held || sticks.touched()) ? byHand(step, padded) : told.by();
        return new Pilot(told.stepped(by, moved, reads, seconds), typed, padded, asked, ground);
    }

    private boolean given(final Step step) {
        return onboard.by() != By.ITSELF && (step.pressed().contains(GIVEN) || step.pressed().contains(GIVES));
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
