package melons.innocent.core.flying;

import java.util.Optional;

import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Near;
import melons.innocent.core.free.Round;
import melons.innocent.core.motion.Spot;

/**
 * A load on an aircraft's hook, or let go by it. It goes and turns by itself, joined to the aircraft by nothing but its
 * rope, which only pulls.
 *
 * @param load  what it is
 * @param hook  where the hook is, from the aircraft's middle of mass
 * @param rope  how long the rope is, in metres
 * @param moves where the load is and how it goes
 * @param on    whether it is on the hook
 * @param pulls how the rope pulls the aircraft, in newtons
 * @param high  how high its foot is over what is under it, as far as that is looked for
 * @param still for how many ticks it has stood still
 * @param round what is round it
 */
public record Slung(Load load, Spot hook, double rope, Moves moves, boolean on, Spot pulls, double high, int still,
                    Round round) {

    /** How far round itself it asks what is there, besides what it reaches, in metres. */
    private static final double LOOKS = 5;
    /** For so many ticks it has lain still, and is let lie. */
    private static final int RESTS = 60;
    /** What faces up no further than so is nothing to stand on. */
    private static final double LEVEL = 0.5;
    /** The rope pulling harder than this share of what it weighs, it hangs. */
    private static final double HANGS = 0.1;
    /** No faster than this over it can the hook be put to it, in metres a second. */
    private static final double SLOWLY = 3;

    /** One lying or hanging there, not yet told of anything round it. */
    public Slung(final Load load, final Spot hook, final double rope, final Moves moves, final boolean on, final Round
            round) {
        this(load, hook, rope, moves, on, new Spot(0, 0, 0), LOOKS, 0, round);
    }

    /** The same with that round it. */
    public Slung in(final Round other) {
        return new Slung(load, hook, rope, moves, on, pulls, high, still, other);
    }

    /** How far round it it asks what is there, in metres. */
    public double asks() {
        return load.reach() + LOOKS;
    }

    /** Where its rope is made fast to it, in the world. */
    public Spot ring() {
        return moves.at().plus(moves.turned().turned(new Spot(0, load.ring(), 0)));
    }

    /** Where the hook of an aircraft that goes as {@code craft} is. */
    public Spot from(final Moves craft) {
        return craft.at().plus(craft.turned().turned(hook));
    }

    /** How far under the hook its foot is, it hanging straight down. */
    public double under() {
        return rope + load.ring() + load.foot();
    }

    /** Whether it hangs from the aircraft: on the hook, and not standing on anything. */
    public boolean hangs(final double gravity) {
        return on && pulls.length() > HANGS * load.mass() * gravity;
    }

    /** The same, the hook told so, the aircraft going as {@code craft}. */
    Slung told(final Hooked hooked, final Moves craft) {
        final boolean reaches = ring().minus(from(craft)).length() <= rope && craft.goes().length() < SLOWLY;
        return hooked.on() == on || hooked.on() && !reaches ? this : new Slung(load, hook, rope, moves, hooked.on(), new
                Spot(0, 0, 0), high, 0, round);
    }

    /** Whether it was let go and lies still, and need not be worked out. */
    boolean rests() {
        return !on && still > RESTS;
    }

    /** What is under it, as far as it looks. */
    Optional<Near> below() {
        final Spot foot = moves.at().plus(new Spot(0, -load.foot(), 0));
        return round.near(foot, LOOKS).stream().filter(near -> near.out().up() > LEVEL).min((one, other) -> Double
                .compare(one.far(), other.far()));
    }
}
