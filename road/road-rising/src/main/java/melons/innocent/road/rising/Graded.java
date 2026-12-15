package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Heights made into specifications: each road parted into lengths as long as its change of slope takes, each rising
 * from the height at its one end to that at its other; its own sections parted where those are, and otherwise as they
 * were. Where a road leaves another it begins as high as that one comes to be.
 *
 * @param network   the roads, level
 * @param roads     each looked at
 * @param heights   how high each place of theirs is, in metres
 * @param gates     how high each gate a road starts or ends at is, where that is known
 */
record Graded(Network network, Map<String, Sampled> roads, double[] heights, Map<End, Double> gates)
        implements Scalar {

    private static final double METRE = 100;
    private static final double PERCENT = 100;
    /** A change of slope is never shorter than so many metres for each km/h. */
    private static final double SHORTEST = 0.6;
    /** No further over the ground than the one, nor under it than the other, a road is on it, in metres. */
    private static final double LEVEL = 0.03;
    private static final double SUNK = 0.3;
    /** How near two places along a road are to be one, in centimetres. */
    private static final double NEAR = 1;

    /** The same, its gates as high as {@code known} says. */
    Graded meeting(final Map<End, Double> known) {
        return new Graded(network, roads, heights, known);
    }

    Network raised() {
        return new Network(network.governed(), network.roads().stream().map(this::graded).toList(),
                network.junctions(), network.forks(), network.separations(), network.landmarks());
    }

    private Road graded(final Road road) {
        final Sampled sampled = roads.get(road.name());
        final double length = road.length().orElseThrow();
        final int parts = (int) Math.max(1, Math.round(length / (SHORTEST * sampled.speed() * METRE)));
        final List<Section> sections = new ArrayList<>();
        double start = 0;
        for (final Section section : road.sections()) {
            final double end = start + section.length().or(0.0);
            double at = start;
            while (at < end - NEAR) {
                final int part = Math.clamp((int) ((at + NEAR) * parts / length), 0, parts - 1);
                final double next = length * (part + 1) / parts;
                final double to = next > end - NEAR ? end : next;
                sections.add(section.then(to - at).rising(slope(road, part, parts)));
                at = to;
            }
            start = end;
        }
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(),
                start(road), road.finish(), sections, road.crossings(), road.carried());
    }

    /** Where it starts: lifted, if that is a place of its own. */
    private End start(final Road road) {
        return road.start() instanceof End.Placed(final Pose at) ? new End.Placed(new Pose(at.x(), at.z(),
                height(roads.get(road.name()), 0) * METRE, at.heading())) : road.start();
    }

    private Grade slope(final Road road, final int part, final int parts) {
        final Sampled sampled = roads.get(road.name());
        final double span = sampled.length() / parts;
        final double from = part == 0 ? gates.getOrDefault(road.start(), height(sampled, 0)) : height(sampled, part
                * span);
        final double to = part == parts - 1 ? gates.getOrDefault(road.finish(), height(sampled, sampled.length()))
                : height(sampled, (part + 1) * span);
        return new Grade((to - from) * METRE / span * PERCENT);
    }

    /** How high it is {@code s} along: between its places as they curve. */
    private double height(final Sampled road, final double s) {
        final int k = Math.clamp((int) (s / road.apart()), 0, road.count() - 2);
        final double on = s / road.apart() - k;
        final double one = heights[road.first() + k];
        final double other = heights[road.first() + k + 1];
        final double height = one + (other - one) * on;
        return height < LEVEL && height > -SUNK ? 0 : height;
    }
}
