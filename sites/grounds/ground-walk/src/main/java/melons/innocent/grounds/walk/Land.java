package melons.innocent.grounds.walk;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.grounds.core.Trodden;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Stacked land as an umbrella object that makes nothing until asked. Which of its tiles are in a place is told from
 * their boxes, which follow from where they are; a tile's own shape is asked of the land only when the tile itself is
 * asked for, which is when something has reached into its box.
 */
final class Land implements Umbrella {

    private final Stacked land;
    private final Map<String, TileAt> named = new HashMap<>();
    private final Map<TileAt, Bounds> boxes = new HashMap<>();
    private final Bounds bounds;
    private final Trodden trodden;

    Land(final Stacked land) {
        this.land = land;
        this.trodden = new Trodden(land.relief());
        Bounds all = null;
        for (final TileAt at : land.tiles()) {
            final Bounds box = land.box(at);
            named.put(at.toString(), at);
            boxes.put(at, box);
            all = all == null ? box : all.and(box);
        }
        this.bounds = Optional.ofNullable(all).orElseThrow(() -> new IllegalArgumentException("land of no tiles"));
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

    @Override
    public List<String> parts(final Bounds where) {
        if (!bounds.overlaps(where)) {
            return List.of();
        }
        // only the tiles of the columns, rows and layers the place reaches, and the one before each, which a place
        // that only touches a face touches too: no tile is looked at one by one
        final double tile = land.relief().tile();
        final double half = land.relief().side() / 2;
        final double back = land.relief().deep() / 2;
        final List<String> parts = new ArrayList<>();
        for (int column = cell(where.least().across() + half, tile) - 1; column <= cell(where.most().across() + half,
                tile); column++) {
            for (int row = cell(where.least().along() + back, tile) - 1; row <= cell(where.most().along() + back,
                    tile); row++) {
                for (int layer = cell(where.least().up(), tile) - 1; layer <= cell(where.most().up(), tile); layer++) {
                    final TileAt at = new TileAt(column, row, layer);
                    if (boxes.containsKey(at) && boxes.get(at).overlaps(where)) {
                        parts.add(at.toString());
                    }
                }
            }
        }
        parts.sort(null);
        return parts;
    }

    /** What it is covered with there as it is drawn; under a wood's trees, what is trodden. */
    @Override
    public Optional<Node> madeOf(final Spot spot) {
        return trodden.at(spot.across(), spot.along()).map(Ground::trodden);
    }

    private int cell(final double far, final double tile) {
        return (int) Math.floor(far / tile);
    }

    @Override
    public Fitted part(final String name) {
        final TileAt at = Optional.ofNullable(named.get(name)).orElseThrow(
                () -> new NoSuchElementException("the land has no tile called " + name));
        return new Fitted(new Frame(land.stack().corner(at)), land.shape(at));
    }
}
