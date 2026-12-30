package melons.innocent.core.offroad;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.step.Situated;
import melons.innocent.core.touch.Hold;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * The state of a vehicle as the off-road engine is handed it and gives it back. There is no road in it: it is a body
 * somewhere, turned some way, and its wheels.
 *
 * @param build   what it is
 * @param moves   where it is and how it goes
 * @param wheels  each of its wheels, in the order its build has them
 * @param steered how far its steering is over, of its lock, to the right as it is more
 * @param asked   what it was last told
 * @param still   for how many ticks it has stood still, told that
 * @param gravity how hard the world pulls, in metres a second each second
 * @param round   what is round it
 * @param through its engine and gears; nothing, where it is driven by the power its sheet says
 * @param behind  what it draws, if it draws anything
 * @param rotor   its rotor, if it flies by one
 */
public record Rough(Build build, Moves moves, List<Wheel> wheels, double steered, Asked asked, int still,
                    double gravity, Round round, Optional<Drivetrain> through, Optional<Behind> behind, Optional<Rotor>
                            rotor) implements Situated<Machine> {

    public Rough {
        wheels = List.copyOf(wheels);
    }

    /** One that draws nothing. */
    public Rough(final Build build, final Moves moves, final List<Wheel> wheels, final double steered,
                 final Asked asked, final int still, final double gravity, final Round round,
                 final Optional<Drivetrain> through) {
        this(build, moves, wheels, steered, asked, still, gravity, round, through, Optional.empty(),
                build.rotary().map(by -> new Rotor()));
    }

    /** One set down: its own nought at {@code at}, turned so, standing as on level ground. */
    public Rough(final Build build, final Spot at, final Turn turned, final double gravity, final Round round) {
        this(build, new Moves(at.plus(turned.turned(build.middle())), turned), build.corners().stream().map(
                corner -> new Wheel(new Hold(1, 0.1, 1, 0, 0, 0))).toList(), 0, new Asked(), 0, gravity, round,
                        Optional.empty());
    }

    /** The same driven by {@code other}. */
    public Rough through(final Drivetrain other) {
        return new Rough(build, moves, wheels, steered, asked, still, gravity, round, Optional.of(other), behind,
                rotor);
    }

    /** The same drawing {@code other}. */
    public Rough drawing(final Behind other) {
        return new Rough(build, moves, wheels, steered, asked, still, gravity, round, through, Optional.of(other),
                rotor);
    }

    /** It, what it draws, and what that draws, one after another. */
    public List<Rough> all() {
        final List<Rough> all = new ArrayList<>(List.of(this));
        behind.ifPresent(one -> all.addAll(one.it().all()));
        return all;
    }

    /** The same, each that it draws too, with what {@code has} round it; that is asked of this first. */
    public Rough round(final Function<Rough, Round> has) {
        final Round own = has.apply(this);
        return new Rough(build, moves, wheels, steered, asked, still, gravity, own, through, behind.map(one ->
                new Behind(one.it().round(has), one.by())), rotor);
    }

    /** The same with that round it. */
    public Rough in(final Round other) {
        return new Rough(build, moves, wheels, steered, asked, still, gravity, other, through, behind, rotor);
    }

    /** Where its own nought is: on the ground under its front axle, when it stands. */
    public Spot nought() {
        return moves.at().minus(moves.turned().turned(build.middle()));
    }

    /** Which way it points. */
    public Spot ahead() {
        return moves.turned().turned(new Spot(0, 0, 1));
    }

    /** Which way its roof is. */
    public Spot over() {
        return moves.turned().turned(new Spot(0, 1, 0));
    }

    /** How fast it goes the way it points: less than nothing, backward. */
    public double speed() {
        return moves.goes().dot(ahead());
    }

    /** How fast its driven wheels turn, as a speed over the ground. */
    public double wheeling() {
        double all = 0;
        for (int k = 0; k < wheels.size(); k++) {
            all += build.corners().get(k).driven() ? wheels.get(k).spins() * build.corners().get(k).radius() : 0;
        }
        return all / Math.max(1, build.driven());
    }

    /** How many of its wheels are on something. */
    public int standing() {
        return (int) wheels.stream().filter(Wheel::stands).count();
    }
}
