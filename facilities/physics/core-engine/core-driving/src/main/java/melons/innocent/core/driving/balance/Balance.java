package melons.innocent.core.driving.balance;

import java.util.List;
import melons.innocent.core.driving.Brought;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.driving.Told;
import melons.innocent.core.step.Correcting;
import melons.innocent.core.step.Engine;
import melons.innocent.core.step.Event;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.step.Said;
import melons.innocent.core.tick.Tick;

/**
 * The first driving engine: a motorcycle by the balance of its lean, after the user's paper. What it is asked is a
 * lean, a share of the most it may lean; its lean follows that as a spring, and its turning follows from its lean: the
 * turning that balances the earth's pull against the bend's, less a part for how its lean gathers, which is what
 * turns it the wrong way for a moment at a turn-in. Slowly it is steered as two wheels a wheelbase apart. Its speed is
 * its drivetrain's pull and its brakes', within one circle of grip with the bend. It is kept on its road, which states
 * how it lies under it, within the road's edges.
 *
 * <p>It keeps nothing and reads nothing but what it is handed, a tick of the world's and what it is told at it; of
 * several things told at one tick the last is what it goes by, and told nothing it is let go of everything. Leaning and
 * turning are to the right as they are more, said here once.
 *
 * @param explaining whether it explains what it works out
 */
public record Balance(Explaining explaining) implements Engine<Machine, Balanced, Why>, Correcting<Machine, Balanced, Why,
        Brought> {

    private static final double CM = 100;

    /** Not explaining. */
    public Balance() {
        this(new Explaining());
    }

    @Override
    public Explained<Machine, Balanced, Why> simulated(final Balanced before, final Tick tick,
                                                       final List<? extends Event<Machine>> events) {
        final double seconds = tick.seconds();
        final Told told = told(events);
        final double pull = before.facts().gravity().pull() / CM;
        final double speed = before.speed();
        final Leant own = before.own();
        final Lie lie = before.course().at(own.along());
        final Leaning.Lean lean = new Leaning(before.bike(), pull).leant(own, Math.atan(lie.tilt()), speed, told,
                seconds);
        final Turning.Turn turn = new Turning(before.bike(), pull).turned(lean, speed, told.steer());
        final Speeding.Sped sped = new Speeding(before.bike(), pull).sped(speed, turn.yaw(), lie, before.drive(), told,
                seconds);
        final Kept.Moved moved = new Kept(before.bike().reach()).moved(own, lie, before.course(), sped.speed(),
                turn.yaw(), seconds);
        final Leant next = new Leant(moved.along(), moved.aside(), moved.off(), lean.lean(), lean.rate(), lean.aimed(),
                turn.yaw());
        final double rolled = before.going().rolled() + moved.speed() * seconds * CM;
        final Balanced after = new Balanced(before.bike(), before.course(), next.going(before.course(), moved.speed(),
                rolled), sped.pulled().drive(), before.facts(), next);
        final Why why = explaining.on() ? new Why.Worked(lean, turn, sped, moved.met()) : Why.Unsaid.UNSAID;
        final List<Said> said = moved.met().<Said>map(met -> met).stream().toList();
        return new Explained<>(after, why, said);
    }

    /**
     * Where the core found something in its way: the motorcycle where it was brought to on its road, going on as that
     * left it, leaning as the step had it.
     */
    @Override
    public Explained<Machine, Balanced, Why> correctionS1(final Balanced before, final Tick tick,
                                                          final Explained<Machine, Balanced, Why> stepped,
                                                          final List<Brought> found) {
        if (found.isEmpty()) {
            return stepped;
        }
        final Brought brought = found.getLast();
        final Balanced after = stepped.state();
        final Leant own = after.own();
        final Brought.On on = brought.on(after.course(), own.along(), after.bike().reach());
        final Leant leant = new Leant(on.along(), on.aside(), on.off(), own.lean(), own.leaning(), own.aimed(), brought
                .yaw());
        return new Explained<>(new Balanced(after.bike(), after.course(), leant.going(after.course(), after.speed()
                * brought.kept(), after.going().rolled()), after.drive(), after.facts(), leant), stepped.why(), stepped
                        .said());
    }

    /** The last thing told among {@code events}; nothing done, if none is. */
    private Told told(final List<? extends Event<Machine>> events) {
        Told last = new Told();
        for (final Event<Machine> event : events) {
            if (event instanceof Told one) {
                last = one;
            }
        }
        return last;
    }
}
