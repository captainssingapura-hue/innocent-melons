package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * What holds a line's rope up, and so how high the rope is anywhere along it: it hangs in a shallow curve from each to
 * the next. Each says how high its own foot is, so nothing is asked of the land for this.
 *
 * @param all in order along the line: the lower station's end, each tower, the upper station's end
 */
public record Held(List<Tower> all) implements Scalar {

    /** How much of a span the rope sags in its middle. */
    static final double SAG = 0.02;

    public Held {
        all = List.copyOf(all);
    }

    /** The towers alone: what stands between the two stations. */
    public List<Tower> towers() {
        return all.subList(1, all.size() - 1);
    }

    /** How high the rope is so far along the line, over the level heights are said from. */
    public double rope(final double far) {
        if (far <= all.getFirst().far()) {
            return all.getFirst().foot().up() + all.getFirst().high();
        }
        for (int at = 1; at < all.size(); at++) {
            final Tower from = all.get(at - 1);
            final Tower to = all.get(at);
            if (far <= to.far()) {
                final double span = to.far() - from.far();
                final double share = span == 0 ? 0 : (far - from.far()) / span;
                final double low = from.foot().up() + from.high();
                final double high = to.foot().up() + to.high();
                return low + (high - low) * share - 4 * SAG * span * share * (1 - share);
            }
        }
        return all.getLast().foot().up() + all.getLast().high();
    }
}
