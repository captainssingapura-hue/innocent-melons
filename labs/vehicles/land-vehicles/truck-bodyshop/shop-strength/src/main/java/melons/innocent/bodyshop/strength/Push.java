package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.spec.Place;
import melons.innocent.parts.core.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A skeleton pushed harder and harder: it gives a little everywhere, as metal does, until the end of some bar bears no
 * more, and turns there from then on as on a stiff hinge; and so on, end by end. How far it moves is worked out as if
 * it were small, and nothing buckles.
 *
 * @param skeleton the skeleton
 * @param metal    what it is made of
 * @param joints   how much of its strength the metal keeps by a joint: all, or less where it is welded
 * @param held     the nodes that do not move
 */
record Push(Skeleton skeleton, Material metal, double joints, List<Integer> held) {

    private static final double FIXED = 1e15;
    /** Newtons a square centimetre to the gigapascal, and to the megapascal. */
    private static final double GIGA = 1e5;
    private static final double MEGA = 100;

    /** How it stands: what each member's ends bear, and which have given. */
    private record State(double[][] borne, boolean[][] gone) {
    }

    /** It pushed {@code way} at the nodes {@code at}, each its share of the push, until they have moved {@code far}. */
    Pushed until(final Map<Integer, Double> at, final Place way, final double far) {
        final int members = skeleton.members().size();
        final State state = new State(new double[members][12], new boolean[members][2]);
        final List<Pushed.Step> steps = new ArrayList<>(List.of(new Pushed.Step(0, 0, "")));
        final double[] wanted = wanted(at, way);
        double moved = 0;
        double newtons = 0;
        while (moved < far) {
            final double[] moves = new Solved(sides(state)).of(wanted);
            double each = 0;
            for (int k = 0; k < moves.length; k++) {
                each += wanted[k] * moves[k];
            }
            final double[][] more = more(moves, state);
            final double most = (far - moved) / each;
            double least = most;
            int gives = -1;
            for (int m = 0; m < 2 * members; m++) {
                if (!state.gone()[m / 2][m % 2] && skeleton.members().get(m / 2).walls().isPresent()) {
                    final double until = until(m / 2, m % 2, state.borne()[m / 2], more[m / 2], least);
                    if (until < least) {
                        least = until;
                        gives = m;
                    }
                }
            }
            for (int m = 0; m < members; m++) {
                for (int k = 0; k < 12; k++) {
                    state.borne()[m][k] += least * more[m][k];
                }
            }
            moved += least * each;
            newtons += least;
            if (gives < 0) {
                steps.add(new Pushed.Step(far, newtons, ""));
                break;
            }
            state.gone()[gives / 2][gives % 2] = true;
            steps.add(new Pushed.Step(moved, newtons, skeleton.members().get(gives / 2).of()));
        }
        return new Pushed(steps);
    }

    /** What is wanted of every node: each at which it is pushed its share of a push {@code way}. */
    private double[] wanted(final Map<Integer, Double> at, final Place way) {
        final double[] wanted = new double[6 * skeleton.nodes().size()];
        at.forEach((node, share) -> {
            wanted[6 * node] += share * way.across();
            wanted[6 * node + 1] += share * way.up();
            wanted[6 * node + 2] += share * way.along();
        });
        return wanted;
    }

    /** How much harder it may be pushed until that end of member {@code m} gives, or {@code most}. */
    private double until(final int m, final int end, final double[] borne, final double[] more, final double most) {
        if (used(m, end, borne, more, most) < 1) {
            return most;
        }
        double low = 0;
        double high = most;
        for (int k = 0; k < 60; k++) {
            final double middle = (low + high) / 2;
            if (used(m, end, borne, more, middle) < 1) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return high;
    }

    /** How much of what that end of member {@code m} can bear it bears, bent both ways and pulled or pressed. */
    private double used(final int m, final int end, final double[] borne, final double[] more, final double by) {
        final Member member = skeleton.members().get(m);
        final Walls walls = member.walls().orElseThrow();
        final double strong = metal.yield() * MEGA * (skeleton.jointed().contains(end == 0 ? member.a() : member.b())
                ? joints : 1);
        final int at = 6 * end;
        return Math.abs(borne[at] + by * more[at]) / (strong * walls.area())
                + Math.abs(borne[at + 5] + by * more[at + 5]) / (strong * walls.givingWide())
                + Math.abs(borne[at + 4] + by * more[at + 4]) / (strong * walls.givingDeep());
    }

    /** What each member's ends bear more of when the nodes move by {@code moves}. */
    private double[][] more(final double[] moves, final State state) {
        final double[][] all = new double[skeleton.members().size()][];
        for (int m = 0; m < all.length; m++) {
            final Member member = skeleton.members().get(m);
            final Stiffness stiffness = stiffness(member);
            final double[] ends = new double[12];
            System.arraycopy(moves, 6 * member.a(), ends, 0, 6);
            System.arraycopy(moves, 6 * member.b(), ends, 6, 6);
            final double[] own = stiffness.turned(ends);
            final double[][] k = stiffness.own(state.gone()[m]);
            all[m] = new double[12];
            for (int i = 0; i < 12; i++) {
                for (int j = 0; j < 12; j++) {
                    all[m][i] += k[i][j] * own[j];
                }
            }
        }
        return all;
    }

    /** What every node's moves and turns count for in what each bears. */
    private double[][] sides(final State state) {
        final int many = 6 * skeleton.nodes().size();
        final double[][] sides = new double[many][many];
        for (int m = 0; m < skeleton.members().size(); m++) {
            final Member member = skeleton.members().get(m);
            final double[][] k = stiffness(member).placed(state.gone()[m]);
            for (int i = 0; i < 12; i++) {
                for (int j = 0; j < 12; j++) {
                    sides[number(member, i)][number(member, j)] += k[i][j];
                }
            }
        }
        for (final int node : held) {
            for (int i = 0; i < 3; i++) {
                sides[6 * node + i][6 * node + i] += FIXED;
            }
        }
        return sides;
    }

    private int number(final Member member, final int way) {
        return way < 6 ? 6 * member.a() + way : 6 * member.b() + way - 6;
    }

    private Stiffness stiffness(final Member member) {
        return new Stiffness(member, skeleton.nodes().get(member.a()), skeleton.nodes().get(member.b()),
                metal.stiffness() * GIGA);
    }
}
