package melons.innocent.grounds.walk;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import com.example.fxsuite.taxonomy.Leaf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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

    /** How far under its foot a trunk goes, so none hangs over falling ground, and the tallest a tree may be. */
    private static final double UNDER = 150;
    private static final double TALLEST = 2_000;
    private static final double WIDEST = 40;

    private final Relief land;
    private final Heights heights;
    private final Bounds bounds;
    private final Map<String, Fitted> made = new ConcurrentHashMap<>();

    TreesInScene(final Relief land, final Heights heights, final Bounds over) {
        this.land = land;
        this.heights = heights;
        this.bounds = new Bounds(new Spot(over.least().across(), over.least().up() - UNDER, over.least().along()),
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
        final Spot middle = where.least().plus(where.most()).times(0.5);
        final double reach = Math.max(where.most().across() - where.least().across(), where.most().along() - where
                .least().along()) / 2 + WIDEST;
        final List<String> parts = new ArrayList<>();
        for (final Grown one : heights.grown(middle.across(), middle.along(), reach, land::high)) {
            if (one.sort().tree()) {
                final Fitted tree = fitted(one);
                if (tree.round().overlaps(where)) {
                    final String name = name(one.foot());
                    made.putIfAbsent(name, tree);
                    parts.add(name);
                }
            }
        }
        parts.sort(null);
        return parts;
    }

    @Override
    public Fitted part(final String name) {
        return made.computeIfAbsent(name, asked -> {
            final String[] said = asked.split(" ");
            if (said.length != 3 || !"tree".equals(said[0])) {
                throw new NoSuchElementException("no tree is called " + asked);
            }
            final double across = Double.parseDouble(said[1]);
            final double along = Double.parseDouble(said[2]);
            return heights.grown(across, along, 2, land::high).stream().filter(one -> one.sort().tree() && name(one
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
        final double out = (tree.sort() == Growing.CONIFER ? 22 : 28) * tree.sized();
        final double high = (tree.sort() == Growing.CONIFER ? 1_000 : 800) * tree.sized();
        return new Fitted(new Frame(tree.foot()), new Plain(new Bounds(new Spot(-out, -UNDER, -out), new Spot(out, high,
                out))));
    }
}
