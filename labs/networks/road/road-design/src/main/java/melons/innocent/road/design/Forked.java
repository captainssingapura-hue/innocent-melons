package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Pose;

/**
 * A fork worked out: one road leaving another, or joining it, from the lanes the two have there. The lanes of the one
 * are the outermost of the other's on that side; its line lies where that puts it, heading as the other heads and
 * bending as it bends.
 *
 * @param fork    it
 * @param through the line of the road it is on
 * @param branch  the road that leaves or joins, worked out
 */
public record Forked(Fork fork, Alignment through, Worked branch) implements Scalar {

    /** How far to either side of a fork the lanes there are counted, in centimetres. */
    private static final double BESIDE = 10;

    /** Whether the branch leaves here; or it joins. */
    public boolean leaving() {
        return fork.gate().equals(branch.road().start());
    }

    /** How many lanes the branch has here. */
    public int lanes() {
        return own().count();
    }

    /**
     * How many lanes the road it is on has where they run together, and how many without the branch; at an end of that
     * road, where others go on from it besides, those the branch leaves them.
     */
    public int[] beside() {
        final int together = theirs(true).count();
        final double beyond = fork.at() + (leaving() ? BESIDE : -BESIDE);
        return new int[] {together, beyond < 0 || beyond > through.road().length() ? Math.max(0, together - lanes())
                : theirs(false).count()};
    }

    /**
     * How many of its lanes the road it is on keeps too: nothing, where they are handed over; as many as there are,
     * where the branch only opens off its edge. Below nothing, or above its own lanes, the two do not agree.
     */
    public int shared() {
        final int[] beside = beside();
        return beside[1] + lanes() - beside[0];
    }

    /** How far across from the line of the road it is on the branch's line is. */
    public double across() {
        return theirs(true).inner(fork.side(), lanes()) - own().inner(fork.side(), lanes());
    }

    /** Where the branch's line is here, and which way it heads, going along it. */
    public Pose gate() {
        final Pose at = through.at(fork.at());
        final double heading = Math.toRadians(at.heading());
        return new Pose(at.x() + across() * StrictMath.cos(heading), at.z() - across() * StrictMath.sin(heading),
                at.up(), at.heading());
    }

    /** How the branch's line bends here, for a centimetre, beside the other. */
    public double curvature() {
        final double bend = through.road().bend().at(fork.at()).value();
        return bend / (1 - bend * across());
    }

    private Lanes own() {
        return new Lanes(branch, leaving() ? Math.min(BESIDE, branch.length()) : Math.max(0,
                branch.length() - BESIDE));
    }

    /** The lanes of the road it is on, where the branch is beside it, or where it is not. */
    private Lanes theirs(final boolean together) {
        final double s = fork.at() + (leaving() == together ? -BESIDE : BESIDE);
        return new Lanes(through.road(), Math.clamp(s, 0, through.road().length()));
    }
}
