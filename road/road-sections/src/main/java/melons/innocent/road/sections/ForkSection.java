package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.spec.Side;

import java.util.Objects;

/**
 * A fork, as specified: a section with three ends, where a road parts in two or two come together, from where they are
 * one carriageway out to the nose, where the ground between them begins. One of the roads leads: it goes on through,
 * and how it lies is said here. The other is a branch of it, and hangs from its edge. So how high the branch is at the
 * nose, how steep, where it is and which way it heads, all follow, and are never said; how it is banked there is.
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
 */
public record ForkSection(String name, Kind kind, End from, Run run, Lanes main, Side side, Lanes branch,
                          Crossfall banked, double nose) implements Section {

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
        if (!(nose > 0) || !Double.isFinite(nose)) {
            throw new IllegalArgumentException(name + "'s roads are some way apart at its nose, not " + nose);
        }
        final int together = kind == Kind.PARTING ? from.lanes().count() : main.count();
        final int alone = kind == Kind.PARTING ? main.count() : from.lanes().count();
        if (alone > together || branch.count() > together || alone + branch.count() < together) {
            throw new IllegalArgumentException(name + " has " + together + " lanes where its roads are one: " + alone
                    + " of the one and " + branch.count() + " of the other are too many or too few for that");
        }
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
