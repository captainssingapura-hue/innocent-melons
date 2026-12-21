package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

/**
 * What can be told of a fork from its specification alone: its three ends, its edge all the way round, how high it is
 * at any place, and the ways through it. A fork where roads come together is one where they part, gone through the
 * other way, so there is one working out for both.
 */
public final class ForkWorks implements Lengthwise {

    private final ForkSection spec;
    private final Parted parted;
    private final boolean backward;
    private final End out;

    public ForkWorks(final ForkSection spec) {
        this.spec = spec;
        this.backward = spec.kind() == ForkSection.Kind.JOINING;
        final Run run = spec.run();
        if (backward) {
            // as it is come to from where the roads are one: first that end, then the same road back from it
            final Side side = spec.side();
            this.out = new Through(spec.from(), run, side).end(spec.main());
            final End far = side == Side.RIGHT ? spec.from() : spec.from().along(spec.from().lanes().width());
            this.parted = new Parted(out.reversed(), new Run(run.length(), new Curvature(-far.bend().value()),
                    new Grade(-far.slope().percent()), new Crossfall(-far.fall().percent())), spec.from().lanes()
                            .reversed(), side == Side.RIGHT ? Side.LEFT : Side.RIGHT, spec.branch().reversed(),
                    new Crossfall(-spec.banked().percent()), spec.nose());
        } else {
            this.parted = new Parted(spec.from(), run, spec.main(), spec.side(), spec.branch(), spec.banked(), spec
                    .nose());
            this.out = parted.through().end(spec.main());
        }
    }

    @Override
    public ForkSection spec() {
        return spec;
    }

    /** The end the road that leads comes in by; and the one it goes out by. */
    public End in() {
        return spec.from();
    }

    public End out() {
        return out;
    }

    /** The branch's end, told the way its traffic goes: out of the fork where roads part, into it where they join. */
    public End branch() {
        return backward ? parted.branch(spec.branch().reversed()).reversed() : parted.branch(spec.branch());
    }

    @Override
    public List<Gate> comes() {
        final Gate main = new Gate(Way.MAIN, in());
        return backward ? List.of(main, new Gate(Way.BRANCH, branch())) : List.of(main);
    }

    @Override
    public List<Gate> goes() {
        final Gate main = new Gate(Way.MAIN, out());
        return backward ? List.of(main) : List.of(main, new Gate(Way.BRANCH, branch()));
    }

    @Override
    public double length(final String comes, final String goes) {
        return length();
    }

    /** How far on it goes, along the edge it is told by. */
    @Override
    public double length() {
        return spec.run().length();
    }

    @Override
    public OptionalDouble height(final double x, final double z) {
        return parted.height(x, z);
    }

    @Override
    public List<Pose> outline(final double apart) {
        final List<List<Pose>> sides = sides(apart);
        final List<Pose> round = new ArrayList<>(sides.get(0));
        round.addAll(sides.get(1));
        round.addAll(sides.get(2).reversed());
        return List.copyOf(round);
    }

    /** The edge away from the branch; the nose, across from the one road to the other; and the branch's outer edge. */
    @Override
    public List<List<Pose>> sides(final double apart) {
        final double length = length();
        final int steps = (int) Math.max(1, Math.ceil(length / apart));
        final Branch branch = parted.branch();
        final List<Pose> far = new ArrayList<>();
        final List<Pose> outer = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double s = length * k / steps;
            far.add(standing(parted.spine().at(s, 0)));
            outer.add(standing(parted.across(s, branch.wide(s))));
        }
        return List.of(far, List.of(standing(parted.spine().at(length, branch.edge(length))), standing(parted.across(
                length, 0))), outer);
    }

    @Override
    public List<List<Pose>> lines(final double apart, final double from, final double to) {
        return new ForkLines(spec, parted).surface(apart, from, to);
    }

    /** Where its lanes' edges are, from so far along it to so far. */
    public List<Ruled> ruled(final double apart, final double from, final double to) {
        return new ForkLines(spec, parted).ruled(apart, from, to);
    }

    @Override
    public List<Way> ways() {
        final boolean right = spec.side() == Side.RIGHT;
        final int alone = (backward ? spec.from().lanes() : spec.main()).count();
        final int together = (backward ? spec.main() : spec.from().lanes()).count();
        final int branch = spec.branch().count();
        final List<Way> ways = new ArrayList<>();
        for (int k = 1; k <= alone; k++) {
            ways.add(way(Way.MAIN, k, right ? k : together - alone + k));
        }
        for (int k = 1; k <= branch; k++) {
            ways.add(way(Way.BRANCH, k, right ? together - branch + k : k));
        }
        return List.copyOf(ways);
    }

    /** The way between lane {@code own} of {@code road}, where it is by itself, and lane {@code one} of them both. */
    private Way way(final String road, final int own, final int one) {
        return backward ? new Way(road, own, Way.MAIN, one) : new Way(Way.MAIN, one, road, own);
    }

    @Override
    public List<Pose> path(final Way way, final double apart) {
        final double length = parted.spine().length();
        final int steps = (int) Math.max(1, Math.ceil(length / apart));
        final List<Pose> path = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            path.add(standing(middle(way, length * k / steps)));
        }
        return new Headed(backward ? path.reversed() : path).poses();
    }

    private Spine.Spot middle(final Way way, final double s) {
        // the works count from the edge away from the branch, where the roads part; a way, from the left as it goes
        final boolean right = spec.side() == Side.RIGHT;
        final int own = backward ? way.in() : way.out();
        final Branch branch = parted.branch();
        if (way.turns()) {
            final int k = right ? own : spec.branch().count() + 1 - own;
            return parted.across(s, (branch.line(s, k - 1) + branch.line(s, k)) / 2);
        }
        final int alone = (backward ? spec.from().lanes() : spec.main()).count();
        final int k = right ? own : alone + 1 - own;
        return parted.spine().at(s, (branch.mainLine(s, k - 1) + branch.mainLine(s, k)) / 2);
    }

    private Pose standing(final Spine.Spot spot) {
        return new Pose(spot.x(), spot.z(), parted.high(spot), 0);
    }
}
