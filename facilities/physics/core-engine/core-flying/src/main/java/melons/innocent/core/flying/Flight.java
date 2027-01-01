package melons.innocent.core.flying;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import melons.innocent.core.air.Air;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Near;
import melons.innocent.core.free.Round;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.step.Situated;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.wing.Flow;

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
 * @param below   what is under it, as far as it looks, and how far under its own nought
 * @param air     the air it is in
 * @param helped  how much is done for whoever flies it
 * @param kept    what is kept in mind for that
 * @param controls where what an aeroplane is flown by is; as it is left standing, of anything else
 * @param rolls   how each of its legs is, if it has any
 * @param slung   what hangs from its hook, or was let go by it
 */
public record Flight(Craft craft, Moves moves, List<Spin> spins, Supply supply, Asked asked, boolean stands, int still,
                     double watts, double gravity, Round round, Optional<Near> below, Air air, Helped helped, Kept kept,
                     Controls controls, List<Rolls> rolls, Optional<Slung> slung)
        implements Situated<Machine> {

    /** How much of what a large rotor's blades leave those of one behind it or under it hit. */
    private static final double CROSSES = 0.4;

    /** Slower than this, in metres a second, no wing is said to stall. */
    private static final double SLOW = 12;
    /** How much of how fast a rotor is to be turned before it rolls is enough. */
    private static final double READY = 0.75;

    public Flight {
        spins = List.copyOf(spins);
        rolls = List.copyOf(rolls);
    }

    /** One set down: its own nought at {@code at}, turned so, its rotors standing, with power without end. */
    public Flight(final Craft craft, final Spot at, final Turn turned, final double gravity, final Round round) {
        this(craft, new Moves(at.plus(turned.turned(craft.middle())), turned), craft.set(), new Supply.Unending(craft
                .watts()), new Asked(), true, 0, 0, gravity, round, Optional.empty(), new Air(), new Helped(), new
                        Kept(), new Controls(), craft.legs() .stream().map(leg -> new Rolls()).toList(),
                                Optional.empty());
    }

    /** It set down anew as {@code there} says, with its power from {@code full}. */
    public Flight set(final Moves there, final Supply full, final double pull, final Round other) {
        return new Flight(craft.upright().burnt(full.spent() - supply.spent()), there, craft.set(), full, new Asked(),
                true, 0, 0, pull, other, below, air, helped, new Kept(), new Controls(), craft.legs().stream().map(leg
                        -> new Rolls()).toList(), Optional.empty());
    }

    /** The same with that round it. */
    public Flight in(final Round other) {
        return in(other, air);
    }

    /** The same with that round it, in {@code blows}. */
    public Flight in(final Round other, final Air blows) {
        return new Flight(craft, moves, spins, supply, asked, stands, still, watts, gravity, other, below, blows,
                helped, kept, controls, rolls, slung);
    }

    /** The same with what of it runs as {@code told}. */
    Flight switched(final Switched told) {
        return new Flight(craft.tailed(told.tail()), moves, spins, supply.switched(told), asked, stands, still, watts,
                gravity, round, below, air, helped, kept, controls, rolls, slung);
    }

    /** The same, but where {@code other} is and standing as that does: only what turns in it has gone on. */
    public Flight held(final Flight other) {
        return new Flight(craft, other.moves, spins, supply, asked, other.stands, other.still, watts, gravity, round,
                below, air, helped, other.kept, controls, other.rolls, other.slung);
    }

    /** The same with its power from {@code other}, as much lighter as that has burnt more. */
    public Flight fed(final Supply other) {
        return new Flight(craft.burnt(other.spent() - supply.spent()), moves, spins, other, asked, stands, still,
                watts, gravity, round, below, air, helped, kept, controls, rolls, slung);
    }

    /** The same with whoever flies it helped so from now on. */
    public Flight helped(final Helped other) {
        return new Flight(craft, moves, spins, supply, asked, stands, still, watts, gravity, round, below, air, other,
                new Kept(), controls, rolls, slung);
    }

    /** The same with its controls so already, as one begun in the air has them. */
    public Flight with(final Controls other) {
        return new Flight(craft, moves, spins, supply, asked, stands, still, watts, gravity, round, below, air, helped,
                kept, other, rolls, slung);
    }

    /** The same with that on its hook, or let go by it; or nothing. */
    public Flight carrying(final Optional<Slung> other) {
        return new Flight(craft, moves, spins, supply, asked, stands, still, watts, gravity, round, below, air, helped,
                kept, controls, rolls, other);
    }

    /** Where its own nought is: on the ground under its middle, when it stands. */
    public Spot nought() {
        return moves.at().minus(moves.turned().turned(craft.middle()));
    }

    /** How it goes through the air. */
    public Spot through() {
        return moves.goes().minus(air.goes());
    }

    /** Which way it points. */
    public Spot ahead() {
        return moves.turned().turned(new Spot(0, 0, 1));
    }

    /** Which way its top is. */
    public Spot over() {
        return moves.turned().turned(new Spot(0, 1, 0));
    }

    /**
     * How much of what each blade of its {@code k}th rotor leaves in the air the next one hits, nought to one: going
     * along and coming down so that the air neither goes down through it nor comes up. Only a large one's is reckoned.
     * Of two, the one behind or under the other hits what that one's leave besides, whenever it lifts.
     */
    public double slaps(final int k) {
        return switch (craft.by()) {
            case MovedBy.Speeds speeds -> 0;
            case MovedBy.Tilting tilting -> k == 0 ? meets(k) : 0;
            case MovedBy.Paired paired -> crosses(k);
            case MovedBy.Stacked stacked -> crosses(k);
            case MovedBy.Swivelled swivelled -> meets(k);
            case MovedBy.Winged winged -> 0;
            case MovedBy.Floating floating -> 0;
        };
    }

    private double crosses(final int k) {
        return k == 0 ? meets(k) : Math.max(meets(k), CROSSES * Math.clamp(spins.get(k).lifts() / (gravity * craft
                .mass() / 2), 0, 1));
    }

    private double meets(final int k) {
        final Fan fan = craft.fans().get(k);
        return new Wash(fan.reach(), air.thick()).meets(spins.get(k).lifts(), through(),
                moves.turned().turned(fan.faces()));
    }

    /** Whether it may be let roll to take off: a rotor that the air is to turn has to be turned fast enough first. */
    public boolean ready() {
        return !(craft.by() instanceof MovedBy.Winged by) || by.blown().stream().allMatch(one -> spins.getLast()
                .turns() >= READY * one.readied());
    }

    /** How fast the rotor the air turns for it goes round, in turns a minute, if it has one in place of wings. */
    public OptionalDouble blown() {
        return craft.by() instanceof MovedBy.Winged by && by.blown().isPresent() ? OptionalDouble.of(Math.abs(spins
                .getLast().turns()) * 30 / Math.PI) : OptionalDouble.empty();
    }

    /** How near its wings are to stalling, by how the air comes at them: one, they do. Nothing, without or standing. */
    public double nears() {
        if (!(craft.by() instanceof MovedBy.Winged winged) || through().length() < SLOW) {
            return 0;
        }
        return winged.wings().nears(flow(), controls.levers());
    }

    /** How many times its own weight its wings and its tail bear just then; nothing, without any or standing. */
    public double bears() {
        if (!(craft.by() instanceof MovedBy.Winged winged) || through().length() < SLOW) {
            return 0;
        }
        return winged.wings().does(flow(), controls.levers()).pushed().up() / craft.mass() / gravity;
    }

    /** How it goes through the air, in its own ways, nothing blowing on it. */
    private Flow flow() {
        final Turn back = moves.turned().back();
        return new Flow(back.turned(through()), back.turned(moves.spins()), air.thick(), List.of(), 1);
    }

    /** How fast its rotors turn, one with another, in turns a minute; where large ones lift it, those. */
    public double rpm() {
        return !(craft.by() instanceof MovedBy.Speeds) ? spins.getFirst().rpm() :
                spins.stream().mapToDouble(Spin::rpm).average().orElse(0);
    }
}
