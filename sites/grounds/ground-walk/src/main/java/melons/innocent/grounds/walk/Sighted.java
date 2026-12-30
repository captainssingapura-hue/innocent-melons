package melons.innocent.grounds.walk;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.grounds.core.growing.GroundBlocks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A land as the blocks of its picture have it. A block near the eye is the ground, and its woods are trees that stand
 * on it; one far off is the land with its woods taken for a part of its shape, as high as the treetops. Which a block
 * is goes by how large it is alone, so a block of either kind meets the other along a wood's height, and the first
 * blocks that are ground are the ones whose trees are drawn: every wood is there once, however near.
 *
 * @param land      the land
 * @param tops      the same land as high as its treetops, where its woods are drawn so
 * @param step      how far apart the points of a block are at least, for it to be far off, in centimetres
 * @param clearings where its groundworks leave no room for trees
 */
record Sighted(Stacked land, Optional<Stacked> tops, double step, Clearings clearings) {

    /**
     * That of {@code land} drawn {@code halvings} finer than its points near the eye, where its blocks from
     * {@code step} on are far off. Its woods are drawn so only if there are trees for whoever is near: with no block
     * so fine, the eye would be under the treetops with nothing but them about it.
     */
    Sighted(final Stacked land, final double step, final int halvings) {
        this(land, step, halvings, new Clearings(land.ground().natural(), land.ground().grounds()));
    }

    private Sighted(final Stacked land, final double step, final int halvings, final Clearings clearings) {
        this(land, land.relief().apart() / (1 << halvings) >= step ? Optional.empty() : land.relief().heights().flatMap(
                heights -> heights.woods().map(woods -> land.having(new Treetops(heights, woods, clearings, land
                        .relief().apart())))), step, clearings);
    }

    /** What a block has to do with the land's woods, where they are drawn as their tops far off. */
    enum Woody {
        /** It is the ground, with its trees or as a part of one with them; or no woods are drawn so. */
        NONE,
        /** It is as high as the treetops, and opens into blocks that are the ground. */
        OPENING,
        /** It is as high as the treetops, and so is what it opens into. */
        FAR
    }

    /** What {@code block} has to do with the woods. */
    Woody woods(final Block block) {
        return tops.isEmpty() || !far(block) ? Woody.NONE : apart(block) / 2 >= step ? Woody.FAR : Woody.OPENING;
    }

    /** How the woods of a block come down at its edges, from {@code base}; nothing, where it is the ground. */
    List<Patch> verge(final Block block, final Spot base) {
        return woods(block) == Woody.NONE ? List.of() : new Verge(shape(block), land.relief()).round(block, base);
    }

    private double apart(final Block block) {
        return land.relief().apart() * block.times() / (1 << block.finer());
    }

    /** Whether a block is far off. */
    boolean far(final Block block) {
        return apart(block) >= step;
    }

    /** The land a block is a piece of: up to its treetops, where the block is far off. */
    Stacked of(final Block block) {
        return far(block) ? tops.orElse(land) : land;
    }

    /** That land, in tiles as large as the block. */
    Relief shape(final Block block) {
        final Relief relief = !far(block) ? land.relief() : tops.isPresent() ? raised(apart(block)) : land.far();
        return block.finer() > 0 ? relief.finer(block.finer()) : relief.blocks(block.times());
    }

    /** The land up to its treetops, for a shape whose points are {@code points} apart. */
    private Relief raised(final double points) {
        final Relief ground = land.far();
        return ground.heights().flatMap(heights -> heights.woods().map(woods -> ground.having(new Treetops(heights,
                woods, clearings, points)))).orElse(ground);
    }

    /**
     * The layers of a block that the surface, or what hangs from it, is in. They are known beforehand but for a block
     * finer than a tile, or one that is higher than the ground.
     */
    List<TileAt> layers(final Block block) {
        if (block.finer() == 0 && of(block) == land) {
            return block.layers();
        }
        final Relief shape = shape(block);
        return new Stack(shape).near((int) Math.round((block.across() + shape.side() / 2) / block.size()), (int) Math
                .round((block.along() + shape.deep() / 2) / block.size()), shape.tile());
    }

    /**
     * The faces of a block, those of all its layers together, by what covers them and from {@code base}. Where trees
     * are drawn standing on it, a wood's are of its floor.
     */
    Map<Cover, List<Patch>> grounds(final Block block, final List<TileAt> layers, final Spot base) {
        final Relief shape = shape(block);
        final Stack stack = new Stack(shape);
        final Map<Cover, List<Patch>> grounds = new LinkedHashMap<>();
        final boolean standing = tops.isPresent() && !far(block);
        for (final TileAt at : layers) {
            final Spot raised = new Spot(0, stack.corner(at).up() - base.up(), 0);
            for (final Sheet sheet : of(block).faces(at, shape).sheets()) {
                final boolean floor = standing && sheet.cover().equals(Ground.FOREST.cover());
                sheet.patches().stream().map(patch -> new Patch(patch.corners().stream().map(corner -> corner.plus(
                        raised)).toList(), patch.facings())).forEach(patch -> grounds.computeIfAbsent(floor ? floor(
                        patch, base) : sheet.cover(), cover -> new ArrayList<>()).add(patch));
            }
        }
        return grounds;
    }

    /** What is seen of a patch of a wood's floor, from {@code base}: or snow or litter, where that lies on it. */
    private Cover floor(final Patch patch, final Spot base) {
        final Spot middle = patch.corners().stream().reduce(Spot::plus).orElseThrow().times(1.0 / patch.corners()
                .size()).plus(base);
        final double upward = patch.facings().stream().mapToDouble(Spot::up).average().orElseThrow();
        final Ground lies = land.relief().beneath(middle.across(), middle.along(), middle.up(), upward);
        return lies == Ground.FOREST ? lies.floor() : lies.cover();
    }

    /**
     * The ground whose trees a block of the picture carries: the largest blocks that are not far off do, and none
     * smaller; nothing, where the land knows of no woods.
     */
    Optional<GroundBlocks> planted(final Block block) {
        return tops.isPresent() && !far(block) && 2 * apart(block) >= step ? Optional.of(land.ground()) : Optional
                .empty();
    }
}
