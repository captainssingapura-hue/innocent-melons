package melons.innocent.maps.aotai.road;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.road.sections.MapWorks;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether piers are clear of every road there is, as each is specified: none stands in one, or nearer beside it than
 * its barriers need. A pier ends under the road it carries, and a road over that is not in its way.
 *
 * @param roads every road there is
 */
public record PiersClear(MapWorks roads) {

    /** How far beside a pier is looked at, and how near to each other, in centimetres. */
    private static final double BESIDE = 100;
    private static final double APART = 50;

    /** Those that are not, in words: which of them, and how far under its head the road is that it stands in. */
    public List<String> problems(final List<Cast> piers) {
        final List<String> problems = new ArrayList<>();
        for (int k = 0; k < piers.size(); k++) {
            final Cast pier = piers.get(k);
            final double head = pier.top().corners().getFirst().up();
            final double foot = pier.foot().corners().getFirst().up();
            final double highest = highest(pier.foot().corners(), head, foot);
            if (highest > foot) {
                problems.add(String.format("pier %d stands in a road %.0f m under its head", k + 1, (head - highest)
                        / 100));
            }
        }
        return problems;
    }

    /** The highest road between two heights over a pier's foot and beside it; or the lower height, where none is. */
    private double highest(final List<Spot> corners, final double head, final double foot) {
        final Spot from = corners.get(0);
        final Spot one = corners.get(1).minus(from);
        final Spot other = corners.get(3).minus(from);
        double highest = foot;
        for (double a = -BESIDE; a <= one.length() + BESIDE; a += APART) {
            for (double b = -BESIDE; b <= other.length() + BESIDE; b += APART) {
                final Spot at = from.plus(one.unit().times(a)).plus(other.unit().times(b));
                for (final double up : roads.levels(at.across(), at.along())) {
                    if (up < head && up > highest) {
                        highest = up;
                    }
                }
            }
        }
        return highest;
    }
}
