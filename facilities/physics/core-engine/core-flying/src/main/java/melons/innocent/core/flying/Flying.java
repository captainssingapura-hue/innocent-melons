package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.free.Met;
import melons.innocent.core.free.Near;
import melons.innocent.core.step.Engine;
import melons.innocent.core.step.Event;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;

/**
 * The flying engine. A tick is worked out in small steps, and each of them the same way: what the air does to each of
 * its rotors pushes it, it is as heavy as it is, and it goes on as all that has it. Nothing in it says whether the
 * aircraft stands, takes off, flies, lands or falls.
 *
 * <p>What it meets is not for it to find. As the off-road engine does, it works its tick out as if nothing were in the
 * way, and the core looks along the way that would be gone; where that comes to anything, the tick is worked out again
 * kept out of that, and looked at again, till nothing more is met.
 *
 * @param explaining whether it says what it worked out
 */
public record Flying(Explaining explaining) implements Engine<Machine, Flight, Why> {

    /** How long a small step is at most, in seconds. */
    private static final double SMALL = 1.0 / 480;
    /** How long it stands still till it is let rest, in seconds. */
    private static final double RESTS = 0.5;
    /** How often a tick is worked out again at the most, having met more. */
    private static final int AGAIN = 4;
    /** From how high, in metres, it looks for what it comes down on, and on wings; what faces up no further is none. */
    private static final double LANDS = 45;
    private static final double LOOKS = 5;
    private static final double LEVEL = 0.5;

    /** Explaining nothing. */
    public Flying() {
        this(new Explaining());
    }

    /** How far round {@code craft} it asks what is there, in metres: what comes down on wings sees the ground sooner.
     * */
    public double asks(final Craft craft) {
        return Math.max(craft.reach(), craft.by() instanceof MovedBy.Winged ? LANDS : LOOKS);
    }

    @Override
    public Explained<Machine, Flight, Why> simulated(final Flight was, final Tick tick,
                                                     final List<? extends Event<Machine>> events) {
        final Flight fed = events.stream().filter(Switched.class::isInstance).map(Switched.class::cast).findFirst()
                .map(was::switched).orElse(was);
        final Flight hooked = events.stream().filter(Hooked.class::isInstance).map(Hooked.class::cast).findFirst()
                .map(told -> fed.carrying(fed.slung().map(one -> one.told(told, fed.moves())))).orElse(fed);
        final Flight before = events.stream().filter(Helped.class::isInstance).map(Helped.class::cast).findFirst()
                .filter(told -> !told.equals(hooked.helped())).map(hooked::helped).orElse(hooked);
        final Asked asked = events.stream().filter(Asked.class::isInstance).map(Asked.class::cast).findFirst()
                .orElseGet(Asked::new);
        final Controls controls = events.stream().filter(Controls.class::isInstance).map(Controls.class::cast)
                .findFirst().orElse(before.controls());
        if (before.still() > RESTS * tick.rate() && asked.equals(before.asked()) && controls.equals(before.controls())
                && before.craft().rests(before.supply()) && before.slung().filter(one -> !one.rests()).isEmpty()) {
            // its engine runs on all the same, and charges what is to be charged
            return new Explained<>(before.fed(before.supply().given(0, tick.seconds())), explaining.on() ? new
                    Why.Worked(0, 0, 0, true) : Why.Unsaid.UNSAID);
        }
        final Optional<Near> below = below(before);
        final Struck struck = new Struck(new ArrayList<>(), new ArrayList<>());
        Working working = worked(before, asked, controls, below, struck, tick.seconds());
        for (int again = 0; again < AGAIN && struck.more(before, working); again++) {
            working = worked(before, asked, controls, below, struck, tick.seconds());
        }
        return new Explained<>(working.done(), explaining.on() ? new Why.Worked(working.lifts(), working.scraping()
                .met(), working.scraping().hardest(), false) : Why.Unsaid.UNSAID);
    }

    /** What is under it, as far as it looks, and how far under what it stands on. */
    private Optional<Near> below(final Flight before) {
        return before.round().near(before.nought(), asks(before.craft())).stream().filter(near ->
                near.out().up() > LEVEL).min(Comparator.comparingDouble(Near::far));
    }

    /**
     * What is met in a tick, as far as that is known.
     *
     * @param met     by the aircraft
     * @param strikes by what hangs from it
     */
    private record Struck(List<Met> met, List<Met> strikes) {

        /** Whether {@code before}, gone the way worked out, would come to more than that, which is added. */
        private boolean more(final Flight before, final Working working) {
            final boolean it = added(met, before.round().met(before.craft().bulk(), before.moves(), working.body()
                    .moves()));
            return working.hung().flatMap(now -> before.slung().map(one -> added(strikes, one.round().met(one.load()
                    .bulk(), one.moves(), now.moves())))).orElse(false) || it;
        }

        private boolean added(final List<Met> to, final List<Met> all) {
            final List<Met> more = all.stream().filter(one -> to.stream().noneMatch(one::same)).toList();
            to.addAll(more);
            return !more.isEmpty();
        }
    }

    private Working worked(final Flight before, final Asked asked, final Controls controls,
                           final Optional<Near> below, final Struck struck, final double seconds) {
        final int steps = (int) Math.ceil(seconds / SMALL - 1e-9);
        final Working working = new Working(before, asked, controls, below, asks(before.craft()), struck
                .met(), struck.strikes(), seconds);
        for (int step = 0; step < steps; step++) {
            working.step(seconds / steps);
        }
        return working;
    }
}
