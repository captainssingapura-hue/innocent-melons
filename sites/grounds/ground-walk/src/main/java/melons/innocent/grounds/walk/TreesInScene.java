package melons.innocent.grounds.walk;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.plants.mocks.PlantMock;
import melons.innocent.grounds.core.Words;
import com.example.fxsuite.taxonomy.Leaf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The trees of a land as one umbrella object that makes nothing until asked: which trees are in a place is asked of
 * the land for that ground alone, a tree being worked out from where its square is, so no list of a land's hundreds
 * of thousands is kept. A tree is its trunk, a solid upright box from under its foot to the middle of its crown, so
 * whoever walks is stopped by it and whoever flies is stopped at its middle and not by its leaves. A tree is named
 * by where its foot is, to the centimetre, and made again from its name alone.
 */
final class TreesInScene implements Umbrella {

    /** The tallest a tree may be, and how far out the widest trunk reaches. */
    private static final double TALLEST = 6_000;
    private static final double WIDEST = 150;
    private static final double SQUARE = 1_500;

    /** A square of ground, by its column and row from the land's middle. */
    private record Square(long column, long row) {
    }

    private final Relief land;
    private final Heights heights;
    private final Bounds bounds;
    private final Map<String, Fitted> made = new ConcurrentHashMap<>();
    /** Which trees stand on each square of ground that has been asked about, which it is many times a step. */
    private final Map<Square, Map<String, Fitted>> standing = new ConcurrentHashMap<>();

    TreesInScene(final Relief land, final Heights heights, final Bounds over) {
        this.land = land;
        this.heights = heights;
        this.bounds = new Bounds(new Spot(over.least().across(), over.least().up() - PlantMock.UNDER, over.least()
                .along()),
                new Spot(over.most().across(), over.most().up() + TALLEST, over.most().along()));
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
        final List<String> parts = new ArrayList<>();
        for (long row = square(where.least().along() - WIDEST); row <= square(where.most().along() + WIDEST); row++) {
            for (long column = square(where.least().across() - WIDEST); column <= square(where.most().across()
                    + WIDEST); column++) {
                standing.computeIfAbsent(new Square(column, row), this::standing).forEach((name, tree) -> {
                    if (tree.round().overlaps(where)) {
                        parts.add(name);
                    }
                });
            }
        }
        parts.sort(null);
        return parts;
    }

    private long square(final double at) {
        return (long) Math.floor(at / SQUARE);
    }

    /** What grows about a spot: the trees of the land's woods, where it knows those, the very ones that are drawn. */
    private List<Grown> about(final double across, final double along, final double reach) {
        return heights.woods().map(woods -> woods.standing(across, along, reach, land::high)).orElseGet(() -> heights
                .grown(across, along, reach, land::high));
    }

    /** The trees whose feet are on one square of ground, by their names, each on one alone. */
    private Map<String, Fitted> standing(final Square on) {
        final Map<String, Fitted> trees = new TreeMap<>();
        for (final Grown one : about((on.column() + 0.5) * SQUARE, (on.row() + 0.5) * SQUARE, SQUARE / 2)) {
            if (one.sort().tree() && square(one.foot().across()) == on.column() && square(one.foot().along()) == on
                    .row()) {
                trees.put(name(one.foot()), fitted(one));
            }
        }
        made.putAll(trees);
        return trees;
    }

    @Override
    public Fitted part(final String name) {
        return made.computeIfAbsent(name, asked -> {
            final List<String> said = new Words(asked).all();
            if (said.size() != 3 || !"tree".equals(said.getFirst())) {
                throw new NoSuchElementException("no tree is called " + asked);
            }
            final double across = Double.parseDouble(said.get(1));
            final double along = Double.parseDouble(said.get(2));
            return about(across, along, 2).stream().filter(one -> one.sort().tree() && name(one
                    .foot()).equals(asked)).findFirst().map(this::fitted).orElseThrow(
                            () -> new NoSuchElementException("no tree is called " + asked));
        });
    }

    /** What a tree is called: by where its foot is, to the centimetre. */
    String name(final Spot foot) {
        return "tree " + Math.round(foot.across()) + " " + Math.round(foot.along());
    }

    /** A tree's trunk as it stands: its frame at its foot, its box from under that to the middle of its crown. */
    Fitted fitted(final Grown tree) {
        return new Fitted(new Frame(tree.foot()), new PlantMock(tree.sort().sheet()).solid(tree.sized())
                .orElseThrow());
    }
}
