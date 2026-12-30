package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.step.Situated;

/**
 * The state of an aircraft as the flying engine is handed it and gives it back.
 *
 * @param craft   what it is
 * @param moves   where it is and how it goes
 * @param spins   each of its rotors, in the order its sheet has them
 * @param supply  what its motors have their power from
 * @param asked   what it was last told
 * @param stands  whether it has come down on something and its motors are let run down
 * @param still   for how many ticks it has stood still, told that
 * @param watts   how much power its motors took in the last tick
 * @param gravity how hard the world pulls, in metres a second each second
 * @param round   what is round it
 */
public record Flight(Craft craft, Moves moves, List<Spin> spins, Supply supply, Asked asked, boolean stands, int still,
                     double watts, double gravity, Round round) implements Situated<Machine> {

    public Flight {
        spins = List.copyOf(spins);
    }

    /** One set down: its own nought at {@code at}, turned so, its rotors standing, with power without end. */
    public Flight(final Craft craft, final Spot at, final Turn turned, final double gravity, final Round round) {
        this(craft, new Moves(at.plus(turned.turned(craft.middle())), turned), craft.fans().stream().map(fan ->
                new Spin()).toList(), new Supply.Unending(craft.watts()), new Asked(), true, 0, 0, gravity, round);
    }

    /** The same with that round it. */
    public Flight in(final Round other) {
        return new Flight(craft, moves, spins, supply, asked, stands, still, watts, gravity, other);
    }

    /** The same with its power from {@code other}. */
    public Flight fed(final Supply other) {
        return new Flight(craft, moves, spins, other, asked, stands, still, watts, gravity, round);
    }

    /** Where its own nought is: on the ground under its middle, when it stands. */
    public Spot nought() {
        return moves.at().minus(moves.turned().turned(craft.middle()));
    }

    /** Which way it points. */
    public Spot ahead() {
        return moves.turned().turned(new Spot(0, 0, 1));
    }

    /** Which way its top is. */
    public Spot over() {
        return moves.turned().turned(new Spot(0, 1, 0));
    }

    /** How fast its rotors turn, one with another, in turns a minute. */
    public double rpm() {
        return spins.stream().mapToDouble(Spin::rpm).average().orElse(0);
    }
}
