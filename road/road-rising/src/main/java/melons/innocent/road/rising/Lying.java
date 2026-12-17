package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Stretch;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What each road asks of its own heights, whatever others there are: to lie as near as may be to where roads lie of
 * themselves, bending no more than it must; on the ground at an end of its own, unless another road is beside it
 * there; no steeper than a road of its class may be; under the ground where it is said to be in a tunnel, the deeper
 * the further in if it goes right through; and nowhere else under it, but on its way there.
 *
 * @param roads  the roads
 * @param middle where the middle of each place's carriageway is, by the place's number
 * @param levels how high they are to lie
 * @param stated how high each place is whose elevation is said, by the place's number: it is that, and asks nothing
 *               else
 * @param gates  how high the ends of roads are that are at junctions, in metres
 */
record Lying(Collection<Sampled> roads, List<double[]> middle, Levels levels, Map<Integer, Double> stated,
             Map<End, Double> gates) implements Scalar {

    /** How dearly an end on the ground is wished, the ground, a tunnel and the steepest slope, beside a bend. */
    private static final double SAME = 1e3;
    /** How dearly what is said is: more than all that is only derived. */
    private static final double SAID = 1e7;
    private static final double UNDER = 1e3;
    private static final double GROUND = 1e2;
    private static final double STEEP = 1e2;
    /** How far from where it would lie is as bad as bending as sharply as may be, in metres. */
    private static final double HIGH = 10;
    private static final double METRE = 100;
    /** How far from a tunnel a road may be under the ground already, in centimetres. */
    private static final double APPROACH = 60_000;
    /** How steeply a tunnel goes on down from its portal. */
    private static final double DOWN = 0.03;

    /** All it asks, the places {@code beside} another road lying as that does and not on the ground. */
    void wished(final Wishes wishes, final Set<Integer> beside) {
        final List<double[]> tunnels = tunnels();
        for (final Sampled road : roads) {
            final int last = road.first() + road.count() - 1;
            at(wishes, gates.get(road.line().road().road().start()), road.first(), road.first() + 1);
            at(wishes, gates.get(road.line().road().road().finish()), last, last - 1);
            if (road.line().road().road().start() instanceof End.Placed && under(road, 0) == 0 && !(road.line()
                    .road().road().finish() instanceof End.Round)
                    && !beside.contains(road.first()) && !stated.containsKey(road.first())) {
                wishes.add(new Wishes.Wish(new int[] {road.first()}, new double[] {1}, 0, SAME, false));
            }
            if (road.line().road().road().finish() instanceof End.Free && under(road, road.length()) == 0
                    && !beside.contains(last) && !stated.containsKey(last)) {
                wishes.add(new Wishes.Wish(new int[] {last}, new double[] {1}, 0, SAME, false));
            }
            if (road.line().road().road().finish() instanceof End.Round) {
                // where it comes back to its start it is as high, and slopes as much
                wishes.add(new Wishes.Wish(new int[] {road.first(), last}, new double[] {1, -1}, 0, SAME, false));
                wishes.add(new Wishes.Wish(new int[] {road.first() + 1, road.first(), last, last - 1}, new double[] {1,
                    -1, -1, 1}, 0, SAME, false));
            }
            for (int k = 0; k < road.count(); k++) {
                lying(wishes, road, k, tunnels);
                sloping(wishes, road, k);
            }
        }
    }

    /** An end at a junction is as high as that, and level there. */
    private void at(final Wishes wishes, final Double up, final int end, final int next) {
        if (up != null) {
            wishes.add(new Wishes.Wish(new int[] {end}, new double[] {1}, up, SAID, false));
            wishes.add(new Wishes.Wish(new int[] {end, next}, new double[] {1, -1}, 0, SAME, false));
        }
    }

    private void lying(final Wishes wishes, final Sampled road, final int k, final List<double[]> tunnels) {
        final int at = road.first() + k;
        if (stated.containsKey(at)) {
            wishes.add(new Wishes.Wish(new int[] {at}, new double[] {1}, stated.get(at), SAID, false));
            return;
        }
        final double under = under(road, road.at(k));
        if (under > 0) {
            wishes.add(new Wishes.Wish(new int[] {at}, new double[] {-1}, under, UNDER, true));
            wishes.add(new Wishes.Wish(new int[] {at}, new double[] {1}, -under, road.apart() / METRE / (HIGH * HIGH),
                    false));
            return;
        }
        wishes.add(new Wishes.Wish(new int[] {at}, new double[] {1}, levels.raised(), road.apart() / METRE
                / (HIGH * HIGH), false));
        final double[] here = middle.get(at);
        if (tunnels.stream().noneMatch(there -> Math.hypot(there[0] - here[0], there[1] - here[1]) < APPROACH)) {
            wishes.add(new Wishes.Wish(new int[] {at}, new double[] {1}, 0, GROUND, true));
        }
    }

    private void sloping(final Wishes wishes, final Sampled road, final int k) {
        final int at = road.first() + k;
        final double apart = road.apart() / METRE;
        if (k > 0) {
            for (final int way : new int[] {-1, 1}) {
                wishes.add(new Wishes.Wish(new int[] {at - 1, at}, new double[] {-way, way}, -road.steep() * apart,
                        STEEP, true));
            }
        }
        if (k > 0 && k < road.count() - 1) {
            final double bend = road.crest() / (apart * apart);
            wishes.add(new Wishes.Wish(new int[] {at - 1, at, at + 1}, new double[] {bend, -2 * bend, bend}, 0, apart,
                    false));
        }
    }

    /** How far under the ground {@code road} is to be {@code s} along it, at least: nothing, in no tunnel. */
    double under(final Sampled road, final double s) {
        for (final Stretch stretch : road.line().road().road().carried()) {
            final double near = road.apart() / 2;
            if (stretch.carrier() instanceof Carrier.Tunnel && s >= stretch.from() - near && s <= stretch.to() + near) {
                if (stretch.from() <= near || stretch.to() >= road.length() - near) {
                    // it comes up out of another road's tunnel, or goes down into it, and has no length to go deep
                    return levels.portal();
                }
                return Math.min(levels.deep(), levels.portal() + DOWN * Math.max(0, Math.min(s - stretch.from(),
                        stretch.to() - s)) / METRE);
            }
        }
        return 0;
    }

    /** Where any road is in a tunnel, or is said to lie under the ground. */
    private List<double[]> tunnels() {
        final List<double[]> tunnels = new ArrayList<>();
        for (final Sampled road : roads) {
            for (int k = 0; k < road.count(); k++) {
                if (under(road, road.at(k)) > 0 || stated.getOrDefault(road.first() + k, 0.0) < 0) {
                    tunnels.add(middle.get(road.first() + k));
                }
            }
        }
        return tunnels;
    }
}
