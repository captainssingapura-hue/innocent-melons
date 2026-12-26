package melons.innocent.bodyshop.spec;

import java.util.ArrayList;
import java.util.List;

/**
 * The outside of a raised roof: how high its middle and its edges are along the cab, both as the reference's side
 * drawing has them; how it curves between those, and how far out its edges are, chosen. In the cab's own frame, in
 * centimetres.
 *
 * @param middle how high its middle is, by how far along
 * @param edge   how high its edges are
 * @param out    how far out those are
 * @param full   how full its curve is: two, and it is a parabola's
 */
public record RaisedRoof(Flowing middle, Flowing edge, double out, double full) {

    /** That of the reference's tallest sleeper. */
    RaisedRoof() {
        this(new Flowing(List.of(-130.0, -87.0, -59.0, -31.0, -9.0, 14.0, 50.0, 75.0, 97.0, 117.0, 131.6),
                List.of(289.0, 285.8, 281.8, 275.2, 267.6, 258.2, 237.8, 218.8, 201.6, 180.3, 159.2)),
                new Flowing(List.of(-130.0, -86.0, -63.0, -32.0, 4.0, 43.0, 72.6, 90.6),
                        List.of(259.5, 256.8, 253.2, 245.8, 232.8, 211.8, 188.1, 168.7)), 95, 2.2);
    }

    /** How high it is {@code across} from the middle, {@code along}. */
    public double up(final double across, final double along) {
        final double low = edge.of(along);
        return low + (middle.of(along) - low) * (1 - Math.pow(Math.min(1, Math.abs(across) / out), full));
    }

    /** How steeply {@code line} goes up ahead at {@code along}. */
    double steep(final Flowing line, final double along) {
        final double near = 0.5;
        return (line.of(along + near) - line.of(along - near)) / (2 * near);
    }

    /** The places {@code under} its edge, square to that, at each {@code along}; {@code across} from the middle. */
    List<Place> edged(final double under, final double across, final List<Double> along) {
        final List<Place> all = new ArrayList<>();
        for (final double at : along) {
            final Place down = new Place(0, -1, steep(edge, at)).unit().times(under);
            all.add(new Place(across, edge.of(at), at).plus(down));
        }
        return all;
    }
}
