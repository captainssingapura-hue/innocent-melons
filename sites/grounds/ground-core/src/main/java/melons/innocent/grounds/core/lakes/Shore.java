package melons.innocent.grounds.core.lakes;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The shore of a lake: a closed line, its corners going round it once, the first not said again at its end. In
 * centimetres; how high it lies is not its to say.
 */
public record Shore(List<Spot> corners) {

    /** A spot on it, the way out of the lake there, and how far along it that is from its first corner. */
    public record Step(Spot spot, Spot out, double gone) {
    }

    public Shore {
        if (corners.size() > 1 && corners.getFirst().equals(corners.getLast())) {
            corners = corners.subList(0, corners.size() - 1);
        }
        if (corners.size() < 3) {
            throw new IllegalArgumentException("a shore goes round something: " + corners);
        }
        // all go round the one way, so that out of the lake is always on the same hand
        corners = List.copyOf(twice(corners) > 0 ? corners : corners.reversed());
    }

    private double twice(final List<Spot> round) {
        double twice = 0;
        for (int at = 0; at < round.size(); at++) {
            final Spot here = round.get(at);
            final Spot next = round.get((at + 1) % round.size());
            twice += here.across() * next.along() - next.across() * here.along();
        }
        return twice;
    }

    /** How much ground is within it, in square centimetres. */
    public double area() {
        return twice(corners) / 2;
    }

    /** How far a spot is within it; less than nothing, outside. */
    public double within(final double across, final double along) {
        boolean inside = false;
        double least = Double.MAX_VALUE;
        for (int at = 0; at < corners.size(); at++) {
            final Spot from = corners.get(at);
            final Spot to = corners.get((at + 1) % corners.size());
            final double x = to.across() - from.across();
            final double z = to.along() - from.along();
            final double length = x * x + z * z;
            final double share = length == 0 ? 0 : Math.clamp(((across - from.across()) * x + (along - from.along())
                    * z) / length, 0, 1);
            final double dx = across - from.across() - share * x;
            final double dz = along - from.along() - share * z;
            least = Math.min(least, dx * dx + dz * dz);
            if (from.along() > along != to.along() > along && across < from.across() + x * (along - from.along()) / z) {
                inside = !inside;
            }
        }
        return inside ? Math.sqrt(least) : -Math.sqrt(least);
    }

    /** Spots all round it, no more than {@code apart} from each to the next. */
    public List<Step> steps(final double apart) {
        final List<Step> steps = new ArrayList<>();
        double gone = 0;
        for (int at = 0; at < corners.size(); at++) {
            final Spot from = corners.get(at);
            final Spot way = corners.get((at + 1) % corners.size()).minus(from);
            final double length = Math.hypot(way.across(), way.along());
            final int many = (int) Math.ceil(length / apart);
            for (int step = 0; step < many; step++) {
                steps.add(new Step(from.plus(way.times((step + 0.5) / many)), new Spot(way.along() / length, 0, -way
                        .across() / length), gone + length * (step + 0.5) / many));
            }
            gone += length;
        }
        return steps;
    }
}
