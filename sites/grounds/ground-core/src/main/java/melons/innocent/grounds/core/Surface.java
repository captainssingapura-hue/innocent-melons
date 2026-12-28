package melons.innocent.grounds.core;

import com.example.fxsuite.math.graph.Graph;
import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;

/**
 * The top of a piece of ground as a shape of its own: the graph of its named points and the lines between them, the
 * surface being filled in between, straight from point to point. Of a pitch, four points and the flat they bound; of a
 * garden, rows of points over its hill and its pond. Asked more coarsely it is the same surface at fewer of its points.
 * Where a pit is dug in it, it is the pit's floor and sides, to the pit's very edge, wherever its own points are.
 */
public record Surface(Graph<Corner, Straight> graph, Lattice lattice, List<Dug> pits) implements Scalar {

    public Surface {
        pits = List.copyOf(pits);
    }

    /** With nothing dug in it. */
    public Surface(final Graph<Corner, Straight> graph, final Lattice lattice) {
        this(graph, lattice, List.of());
    }

    /** The same with {@code dug} in it. */
    Surface with(final List<Dug> dug) {
        return new Surface(graph, lattice, dug);
    }

    /** The same with only what is dug over or under {@code box}, as far as that goes. */
    Surface within(final Bounds box) {
        return new Surface(graph, lattice, pits.stream().filter(pit -> pit.over(box)).map(pit -> pit.within(box))
                .toList());
    }

    /**
     * How high it is over the spot so far across and along. Whatever is dug there is asked first; the ground itself
     * has only what that leaves.
     */
    public double high(final double across, final double along) {
        double high = bare(across, along);
        for (final Dug pit : pits) {
            high = Math.min(high, pit.high(across, along));
        }
        return high;
    }

    /**
     * How high it is there with nothing dug in it; beyond its edge, as at its edge. Between four of its
     * points it is two flat triangles, parted along the line from the first of them to the one opposite: the very
     * triangles it is drawn as, so nobody stands over or under what is seen.
     */
    double bare(final double across, final double along) {
        final double u = Math.clamp((across - lattice.across()) / lattice.wide(), 0, lattice.columns() - 1);
        final double v = Math.clamp((along - lattice.along()) / lattice.deep(), 0, lattice.rows() - 1);
        final int column = Math.min((int) u, lattice.columns() - 2);
        final int row = Math.min((int) v, lattice.rows() - 2);
        final double s = u - column;
        final double t = v - row;
        final double first = lattice.high(column, row);
        final double beside = lattice.high(column + 1, row);
        final double beyond = lattice.high(column, row + 1);
        final double opposite = lattice.high(column + 1, row + 1);
        return s >= t ? first + s * (beside - first) + t * (opposite - beside)
                : first + s * (opposite - beyond) + t * (beyond - first);
    }

    /** Which way it faces over that spot: upward, leaning down its slope, or as the pit there does. */
    public Spot facing(final double across, final double along) {
        double high = bare(across, along);
        Optional<Dug> in = Optional.empty();
        for (final Dug pit : pits) {
            if (pit.high(across, along) < high) {
                high = pit.high(across, along);
                in = Optional.of(pit);
            }
        }
        return in.map(pit -> pit.facing(across, along)).orElseGet(() -> leaning(across, along));
    }

    /** Which way it faces there with nothing dug in it. */
    Spot leaning(final double across, final double along) {
        final double by = Math.min(lattice.wide(), lattice.deep()) / 2;
        return new Spot((bare(across - by, along) - bare(across + by, along)) / (2 * by), 1,
                (bare(across, along - by) - bare(across, along + by)) / (2 * by)).unit();
    }

    /** How high the point in that column of that row is, and where, with nothing dug in it. */
    public Spot point(final int column, final int row) {
        return new Spot(lattice.across() + column * lattice.wide(), lattice.high(column, row),
                lattice.along() + row * lattice.deep());
    }

    /** The least and the most it is high over {@code over}'s footprint, as that box's up. */
    public Bounds reach(final Bounds over) {
        double least = Double.POSITIVE_INFINITY;
        double most = Double.NEGATIVE_INFINITY;
        final int from = (int) Math.floor((over.least().across() - lattice.across()) / lattice.wide());
        final int to = (int) Math.ceil((over.most().across() - lattice.across()) / lattice.wide());
        final int first = (int) Math.floor((over.least().along() - lattice.along()) / lattice.deep());
        final int last = (int) Math.ceil((over.most().along() - lattice.along()) / lattice.deep());
        // between its points it is straight: over a footprint it is highest and lowest at a point of the rows round
        for (int row = first; row <= last; row++) {
            for (int column = from; column <= to; column++) {
                least = Math.min(least, lattice.high(column, row));
                most = Math.max(most, lattice.high(column, row));
            }
        }
        for (final Dug pit : pits) {
            // under what is dug over any of it, it may be as low as that is anywhere
            if (pit.over(over)) {
                least = Math.min(least, pit.round().least().up());
            }
        }
        return new Bounds(new Spot(over.least().across(), least, over.least().along()), new Spot(over.most().across(),
                most, over.most().along()));
    }
}
