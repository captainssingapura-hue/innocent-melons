package melons.innocent.core.driving.four;

import java.util.List;
import melons.innocent.core.driving.Brought;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.balance.Kept;
import melons.innocent.core.step.Correcting;
import melons.innocent.core.step.Engine;
import melons.innocent.core.step.Event;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.step.Said;
import melons.innocent.core.tick.Tick;

/**
 * The second driving engine: a car by the balance of the forces on it, as the user's lap demo has its four-wheelers.
 * What it is told to steer is a share of the most it may now pull across to that side; its turning follows that with a
 * lag, and slowly, where forces mean little, it is steered as its front wheels point, the one going over into the
 * other between two speeds, as the motorcycle's balance does. What its tyres give is worked out from what each wheel
 * carries, which is worked out from the forces on it and never said ({@link Transfer}): each tyre holds the less for
 * each unit of load the more it carries ({@link Tyres}), each axle shares one circle of grip between pulling across
 * and pushing along, the drivetrain pulls through the driven wheels alone and the brakes are shared as they are set
 * ({@link Holding}); asked more than they give, it runs wide or its braking lengthens. The road's slopes go into all of
 * it ({@link Slope}): its climb pulls it back, presses it less and moves its weight downhill; its fall across adds to
 * or takes from a turn and moves its weight to the low side; a crest lightens it and a dip presses it. Its body rolls
 * and pitches on its springs by the same forces ({@link Sprung}), to be drawn; that goes into nothing else. It is kept
 * on its road within its edges as a motorcycle is ({@link Kept}).
 *
 * <p>It keeps nothing and reads nothing but what it is handed, a tick of the world's and what it is told at it; of
 * several things told at one tick the last is what it goes by, and told nothing it is let go of everything. Turning
 * and rolling are to the right as they are more, said here once. It goes forward only.
 *
 * @param explaining whether it explains what it works out
 */
public record Grip(Explaining explaining) implements Engine<Machine, Gripped, Why>, Correcting<Machine, Gripped, Why,
        Brought> {

    /** Under this speed it is taken as going this fast, in metres a second, so a balance is never over nothing. */
    private static final double SLOWEST = 0.5;
    private static final double CM = 100;

    /** Not explaining. */
    public Grip() {
        this(new Explaining());
    }

    @Override
    public Explained<Machine, Gripped, Why> simulated(final Gripped before, final Tick tick,
                                                      final List<? extends Event<Machine>> events) {
        final double seconds = tick.seconds();
        final Told told = told(events);
        final double pull = before.pull();
        final Car car = before.car();
        final Held own = before.own();
        final double speed = before.speed();
        final Lie lie = before.lie();
        final Slope slope = before.slope();
        final Limits limits = new Limits(car, pull);
        final Pulled pulled = before.drive().pulled(speed, told, seconds);
        final Pushing pushing = new Pushing(car, pulled.pull(), told);
        final Holding.Forces forces = new Holding(limits, slope, own, speed).held(turned(limits, slope, own, speed,
                told.steer(), seconds), pushing);
        final double gathered = forces.ahead() / car.mass() + pushing.resist() - slope.back(pull);
        final double next = Math.max(0, speed + gathered * seconds);
        // how hard its tyres pushed it along, by what it truly gathered: holding it still on a hill, too
        final double pushed = (next - speed) / seconds + slope.back(pull) - pushing.resist();
        final Kept.Moved moved = new Kept(car.reach()).moved(own.along(), own.aside(), own.off(), lie,
                before.course(), next, forces.yaw(), seconds);
        final Loads loads = limits.loads(slope, moved.speed(), forces.yaw(), pushed);
        final double across = limits.across(slope, moved.speed(), forces.yaw());
        final Sprung.Swing body = new Sprung(car).swung(own, car.mass() * pushed, across, seconds);
        final Held held = new Held(moved.along(), moved.aside(), moved.off(), forces.yaw(), pushed, body.roll(),
                body.rolling(), body.pitch(), body.pitching());
        final double rolled = before.going().rolled() + moved.speed() * seconds * CM;
        final Gripped after = new Gripped(car, before.course(), held.going(before.course(), moved.speed(), rolled),
                pulled.drive(), before.facts(), held);
        final Why why = explaining.on() ? new Why.Worked(loads, new Travel(car, loads, pull), forces.bound(),
                across / car.mass(), pushed, body.roll(), body.pitch(), moved.met()) : Why.Unsaid.UNSAID;
        final List<Said> said = moved.met().<Said>map(met -> met).stream().toList();
        return new Explained<>(after, why, said);
    }

    /**
     * Where the core found something in its way: the car where it was brought to on its road, going on as that left it.
     * Its springs and its drivetrain are as the step had them.
     */
    @Override
    public Explained<Machine, Gripped, Why> correctionS1(final Gripped before, final Tick tick,
                                                         final Explained<Machine, Gripped, Why> stepped,
                                                         final List<Brought> found) {
        if (found.isEmpty()) {
            return stepped;
        }
        final Brought brought = found.getLast();
        final Gripped after = stepped.state();
        final Held own = after.own();
        final Brought.On on = brought.on(after.course(), own.along(), after.car().reach());
        final Held held = new Held(on.along(), on.aside(), on.off(), brought.yaw(), own.pushed(), own.roll(), own
                .rolling(), own.pitch(), own.pitching());
        return new Explained<>(new Gripped(after.car(), after.course(), held.going(after.course(), after.speed()
                * brought.kept(), after.going().rolled()), after.drive(), after.facts(), held), stepped.why(), stepped
                        .said());
    }

    /**
     * How fast it is asked to turn a tick of {@code seconds} on from {@code own}, going {@code speed}, its steering put
     * {@code steer} over: by its forces, a share of the most it may pull across; slowly as its wheels point; no faster
     * than its lock allows; come to with a lag.
     */
    private Holding.Turned turned(final Limits limits, final Slope slope, final Held own, final double speed,
                                  final double steer, final double seconds) {
        final Car car = limits.car();
        final double pulls = steer >= 0 ? steer * limits.most(slope, speed, own, true)
                : steer * limits.most(slope, speed, own, false);
        final double balanced = pulls / Math.max(speed, SLOWEST);
        final double steered = speed * Math.tan(steer * car.lock()) / car.wheelbase();
        final double blend = Math.clamp((speed - car.balanced()) / (car.steered() - car.balanced()), 0, 1);
        final double most = car.locked(speed);
        final double asked = Math.clamp(blend * balanced + (1 - blend) * steered, -most, most);
        final boolean locked = steer != 0 && most > 0 && Math.abs(asked) >= most * (1 - 1e-9);
        return new Holding.Turned(own.yaw() + (asked - own.yaw()) * (1 - Math.exp(-seconds / car.lag())), locked,
                asked);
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
