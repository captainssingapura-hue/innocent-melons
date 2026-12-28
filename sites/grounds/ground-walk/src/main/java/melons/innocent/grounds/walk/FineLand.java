package melons.innocent.grounds.walk;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Column;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heaped;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.Surface;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.grounds.core.Trodden;
import melons.innocent.grounds.core.Words;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Stacked land made finer than its points, as an umbrella object that makes nothing until asked: its parts are the
 * columns of the finest tiles the land is drawn in near the eye, each one solid from the land's bottom to its surface,
 * so what is walked on is the very triangles seen there. There are far too many to know one by one, so nothing is
 * listed: which are in a place is told by arithmetic. What has been worked out of a column is kept while it is asked
 * for and let go when others have been asked for since; asked again it comes out the same.
 */
final class FineLand implements Umbrella {

    /** How many columns' shapes, and how many columns' heights, are kept at most. */
    private static final int SHAPES = 512;
    private static final int SPANS = 16_384;
    private static final String COLUMN = "column ";
    private static final String SOLID = "solid ";

    private final Stack stack;
    private final Trodden trodden;
    private final Relief finer;
    private final double size;
    private final double bottom;
    private final Bounds bounds;
    private final Map<Long, Double> tops = Collections.synchronizedMap(new Kept<>(SPANS));
    private final Map<Long, Umbrella> shapes = Collections.synchronizedMap(new Kept<>(SHAPES));
    private final AtomicInteger made = new AtomicInteger();

    /** What is kept, the longest unasked let go first once there are more than so many. */
    private static final class Kept<K, V> extends LinkedHashMap<K, V> {

        private final int most;

        private Kept(final int most) {
            super(16, 0.75f, true);
            this.most = most;
        }

        @Override
        protected boolean removeEldestEntry(final Map.Entry<K, V> eldest) {
            return size() > most;
        }
    }

    FineLand(final Stacked land) {
        this.finer = land.relief().finer(land.relief().fine());
        this.stack = new Stack(finer);
        this.trodden = new Trodden(finer, one -> top(column(one.column(), one.row())));
        this.size = finer.tile();
        this.bottom = stack.corner(new TileAt(0, 0, stack.lowest())).up();
        // as high as the land's own tiles reach, and a tile of them more: the finer land may be a little higher
        final Bounds tiles = new Land(land).bounds();
        this.bounds = new Bounds(tiles.least(), tiles.most().plus(new Spot(0, land.relief().tile(), 0)));
    }

    /** How many columns' shapes have been worked out so far, all told. */
    int shaped() {
        return made.get();
    }

    @Override
    public Bounds bounds() {
        return bounds;
    }

    @Override
    public Optional<Leaf<?>> space() {
        return Optional.empty();
    }

    @Override
    public Optional<Form> form() {
        return Optional.empty();
    }

    /** What it is covered with there as it is drawn; under a wood's trees, what is trodden. */
    @Override
    public Optional<Node> madeOf(final Spot spot) {
        return trodden.at(spot.across(), spot.along()).map(Ground::trodden);
    }

    private long key(final int column, final int row) {
        return (long) column << 32 | row;
    }

    /** The most the surface is high over a column, worked out the first time it is asked. */
    private double top(final int column, final int row) {
        final Double kept = tops.get(key(column, row));
        if (kept != null) {
            return kept;
        }
        final double top = stack.span(column, row)[1];
        tops.put(key(column, row), top);
        return top;
    }

    @Override
    public List<String> parts(final Bounds where) {
        if (!bounds.overlaps(where) || where.most().up() < bottom) {
            return List.of();
        }
        final double half = finer.side() / 2;
        final double back = finer.deep() / 2;
        final List<String> parts = new ArrayList<>();
        final int first = Math.max(0, cell(where.least().across() + half) - 1);
        final int last = Math.min(stack.across() - 1, cell(where.most().across() + half));
        final int nearest = Math.max(0, cell(where.least().along() + back) - 1);
        final int furthest = Math.min(stack.along() - 1, cell(where.most().along() + back));
        for (int column = first; column <= last; column++) {
            final double from = column * size - half;
            for (int row = nearest; row <= furthest; row++) {
                final double fromRow = row * size - back;
                if (from <= where.most().across() && from + size >= where.least().across()
                        && fromRow <= where.most().along() && fromRow + size >= where.least().along()
                        && where.least().up() <= top(column, row)) {
                    parts.add(COLUMN + column + " " + row);
                }
            }
        }
        parts.sort(null);
        return parts;
    }

    private int cell(final double far) {
        return (int) Math.floor(far / size);
    }

    @Override
    public Fitted part(final String name) {
        final List<String> said = new Words(name).all();
        if (!name.startsWith(COLUMN) || said.size() != 3) {
            throw new NoSuchElementException("the land has no part called " + name);
        }
        try {
            return column(Integer.parseInt(said.get(1)), Integer.parseInt(said.get(2)));
        } catch (final NumberFormatException wrong) {
            throw new NoSuchElementException("the land has no part called " + name);
        }
    }

    /** The surface of a column as it is stood on: what is under it is one solid, and that is its form. */
    private Surface top(final Fitted column) {
        return column.umbrella().part(SOLID + 1).umbrella().form().filter(Heaped.class::isInstance).map(
                Heaped.class::cast).orElseThrow().top();
    }

    private Fitted column(final int column, final int row) {
        final Column one = new Column(finer, column, row);
        Umbrella shape = shapes.get(key(column, row));
        if (shape == null) {
            final List<Umbrella> solids = one.shape().solids();
            final Map<String, Fitted> parts = new LinkedHashMap<>();
            for (int solid = 0; solid < solids.size(); solid++) {
                parts.put(SOLID + (solid + 1), new Fitted(new Frame(), solids.get(solid)));
            }
            shape = new Made(parts);
            shapes.put(key(column, row), shape);
            made.incrementAndGet();
        }
        return new Fitted(new Frame(one.corner()), shape);
    }
}
