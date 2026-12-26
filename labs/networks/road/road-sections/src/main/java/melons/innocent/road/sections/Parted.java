package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.OptionalDouble;

/**
 * A road that parts in two, worked out: where its edges are, how high it is at any place, and its two ends going out.
 * The road that leads keeps its own shape across all of its width. The branch hangs from the line half way between the
 * two roads' edges: it is as high there as the road that leads would be, and falls away from there in its own way,
 * which it comes to little by little. Over the nose's width the one way of falling goes over into the other.
 */
final class Parted {

    private static final double PERCENT = 100;
    /** How far outside its edges a place is still taken as on it, in centimetres. */
    private static final double HAIR = 1e-3;
    private static final int CLOSER = 8;

    private final int inward;
    private final Through through;
    private final Spine spine;
    private final Branch branch;
    /** How much more than the road that leads the branch falls across at the nose, across that road. */
    private final double more;

    /** The road that comes in by {@code from}, the branch leaving it on {@code side}. */
    Parted(final End from, final Run run, final Lanes main, final Side side, final Lanes branch, final Crossfall banked,
           final double nose) {
        this.inward = side.sign();
        this.through = new Through(from, run, side);
        this.spine = through.spine();
        this.branch = side == Side.RIGHT ? new Branch(from.lanes(), main, branch, nose, run.length())
                : new Branch(from.lanes().reversed(), main.reversed(), branch.reversed(), nose, run.length());
        // the branch heads a little off the road that leads, so falls across partly as that rises along
        final double length = run.length();
        final double leans = leans(length);
        final double shorter = 1 - spine.bend(length) * this.branch.near(length);
        final double sine = StrictMath.sin(leans) / shorter;
        this.more = (inward * banked.percent() / PERCENT - sine * through.risen() - StrictMath.cos(leans)
                * through.fallen())
                / (sine * this.branch.swinging(length) + StrictMath.cos(leans));
    }

    Through through() {
        return through;
    }

    Spine spine() {
        return spine;
    }

    Branch branch() {
        return branch;
    }

    /** How high it is at a place on the map; nothing, off it. */
    OptionalDouble height(final double x, final double z) {
        final Spine.Told told = spine.told(x, z);
        return on(told, x, z) ? OptionalDouble.of(high(told.along(), told.in())) : OptionalDouble.empty();
    }

    /** How high it is, or would be if it went on so far, so far along and in. */
    double high(final double s, final double in) {
        return through.high(s, in) - more * through.eased(s) * past(in - branch.hinge(s));
    }

    /** How far past the hinge a place counts as, that is {@code off} past it: gently, over the nose's width. */
    private double past(final double off) {
        final double half = branch.nose() / 2;
        return off <= -half ? 0 : off >= half ? off : (off + half) * (off + half) / (4 * half);
    }

    private boolean on(final Spine.Told told, final double x, final double z) {
        final double length = spine.length();
        if (told.along() < -HAIR || told.in() < -HAIR) {
            return false;
        }
        if (told.along() <= length + HAIR && told.in() <= branch.edge(told.along()) + HAIR) {
            return true;
        }
        final Spine.Told beside = beside(x, z, told.along());
        return beside.in() < 0 ? told.along() <= length + HAIR : beside.along() >= -HAIR && beside.along() <= length
                + HAIR && beside.in() <= branch.wide(beside.along()) + HAIR;
    }

    /** A place told from the branch's near edge: of which place of that, by how far along the spine, and how far on. */
    private Spine.Told beside(final double x, final double z, final double about) {
        double s = about;
        double off = 0;
        for (int k = 0; k < CLOSER; k++) {
            final double[] near = near(s);
            final double ahead = (x - near[0]) * StrictMath.sin(near[2]) + (z - near[1]) * StrictMath.cos(near[2]);
            off = inward * ((x - near[0]) * StrictMath.cos(near[2]) - (z - near[1]) * StrictMath.sin(near[2]));
            s += ahead / near[3];
        }
        return new Spine.Told(s, off);
    }

    /** The branch's near edge: where, which way it heads, and how far it goes for each centimetre of the spine. */
    private double[] near(final double s) {
        final Spine.Spot at = spine.at(s, branch.near(s));
        final double shorter = 1 - spine.bend(s) * branch.near(s);
        return new double[] {at.x(), at.z(), spine.heading(s) + inward * leans(s), StrictMath.hypot(shorter,
                branch.leaving(s))};
    }

    /** How far the branch heads off the road that leads, away from it, in radians. */
    private double leans(final double s) {
        return StrictMath.atan2(branch.leaving(s), 1 - spine.bend(s) * branch.near(s));
    }

    /** Where a place so far from the branch's near edge is, straight across it. */
    Spine.Spot across(final double s, final double off) {
        final double[] near = near(s);
        return new Spine.Spot(near[0] + inward * off * StrictMath.cos(near[2]), near[1] - inward * off
                * StrictMath.sin(near[2]));
    }

    /** How high it is at a place, on it or by it. */
    double high(final Spine.Spot at) {
        final Spine.Told told = spine.told(at.x(), at.z());
        return high(told.along(), told.in());
    }

    /** The end the branch goes out by, {@code lanes} across it. */
    End branch(final Lanes lanes) {
        final double s = spine.length();
        final double[] near = near(s);
        final double leans = leans(s);
        final double shorter = 1 - spine.bend(s) * branch.near(s);
        final double along = (through.risen() + more * branch.swinging(s)) / shorter;
        final double across = through.fallen() + more;
        final double slope = StrictMath.cos(leans) * along - StrictMath.sin(leans) * across;
        final double fall = StrictMath.sin(leans) * along + StrictMath.cos(leans) * across;
        // how fast the branch turns off the road that leads, besides turning as that does
        final double tightens = (spine.to() - spine.from()) / s * branch.near(s) + spine.bend(s) * branch.leaving(s);
        final double turns = (branch.bending(s) * shorter + branch.leaving(s) * tightens) / (near[3] * near[3]);
        final End end = new End(new Pose(near[0], near[1], high(s, branch.near(s)), StrictMath.toDegrees(near[2])),
                new Grade(slope * PERCENT), new Crossfall(inward * fall * PERCENT), new Curvature(inward
                        * (spine.bend(s) + turns) / near[3]), lanes);
        return inward > 0 ? end : end.along(-lanes.width());
    }
}
