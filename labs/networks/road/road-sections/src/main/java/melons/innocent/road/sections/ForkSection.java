package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.spec.Side;

import java.util.Objects;
import java.util.Optional;

/**
 * A fork, as specified: a section with three ends, where a road parts in two or two come together, from where they are
 * one carriageway out to the nose, where the ground between them begins. One of the roads leads: it goes on through,
 * and how it lies is said here. The other is a branch of it, and hangs from its edge. So how high the branch is at the
 * nose, how steep, where it is and which way it heads, all follow, and are never said; how it is banked there is.
 *
 * <p>On a road for both ways it is told the way the traffic goes that its branch is of, and hangs from that
 * carriageway's edge on the right; what goes the other way goes on past it, by itself, as on the road it is of.
 *
 * @param name   what it is called
 * @param kind   whether the roads part or come together, the way the traffic goes
 * @param from   the end the leading road comes in by
 * @param run    how that road goes on through
 * @param main   what lies across that road where it goes out
 * @param side   on which side of it the branch is
 * @param branch what lies across the branch at the nose
 * @param banked how the branch falls across at the nose, to the right
 * @param nose   how far apart the two roads' edges are there, in centimetres
 * @param both   how the road that leads is shared, where it is one road for both ways; nothing, where it goes one way
 */
public record ForkSection(String name, Kind kind, End from, Run run, Lanes main, Side side, Lanes branch,
                          Crossfall banked, double nose, Optional<BothWays> both) implements Section {

    /** How much wider a road may be than what goes either way on it: what is worked out is so near. */
    private static final double HAIR = 1e-6;

    /** Whether one road becomes two, or two become one. */
    public enum Kind {
        PARTING, JOINING
    }

    public ForkSection {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a fork has a name");
        }
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(run, "run");
        Objects.requireNonNull(side, "side");
        Objects.requireNonNull(banked, "banked");
        if (run.going() != 0 || run.ending() != 0) {
            throw new IllegalArgumentException(name + " begins or ends where its road is still leaning over");
        }
        if (!(nose > 0) || !Double.isFinite(nose)) {
            throw new IllegalArgumentException(name + "'s roads are some way apart at its nose, not " + nose);
        }
        final int together = kind == Kind.PARTING ? from.lanes().count() : main.count();
        final int alone = kind == Kind.PARTING ? main.count() : from.lanes().count();
        if (alone > together || branch.count() > together || alone + branch.count() < together) {
            throw new IllegalArgumentException(name + " has " + together + " lanes where its roads are one: " + alone
                    + " of the one and " + branch.count() + " of the other are too many or too few for that");
        }
        Objects.requireNonNull(both, "both");
        if (both.isPresent() && (side != Side.RIGHT || branch.count() > both.get().ahead().count() || Math.abs(both
                .get().width() - from.lanes().width()) > HAIR || Math.abs(both.get().width() - main.width()) > HAIR)) {
            throw new IllegalArgumentException(name + " is on a road for both ways: its branch is on the right of the"
                    + " way it is told, of no more lanes than go that way, and the road is as wide as both ways are");
        }
    }

    /** One on a road for one way. */
    public ForkSection(final String name, final Kind kind, final End from, final Run run, final Lanes main,
                       final Side side, final Lanes branch, final Crossfall banked, final double nose) {
        this(name, kind, from, run, main, side, branch, banked, nose, Optional.empty());
    }

    /** This, on one road for both ways. */
    public ForkSection shared(final BothWays ways) {
        return new ForkSection(name, kind, from, run, main, side, branch, banked, nose, Optional.of(ways));
    }

    @Override
    public Works works() {
        return new ForkWorks(this);
    }

    /** How many lanes the two roads both have where they are one: none, each lane is the one's or the other's. */
    public int shared() {
        return main.count() + from.lanes().count() + branch.count() - 2 * Math.max(main.count(), from.lanes()
                .count());
    }
}
