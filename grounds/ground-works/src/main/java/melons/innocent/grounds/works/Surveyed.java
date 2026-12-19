package melons.innocent.grounds.works;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.List;

/**
 * The base map as blocks for rays: every tile of the land, every building and every groundwork, each its box and how
 * much it passes. A tile passes as much as is empty of it; a building as much as its windows are of its walls, said
 * roughly; a groundwork nothing where solid, and nearly all where it is piers.
 */
public record Surveyed(Sited sited, boolean works) {

    /** How much of a ray a building passes: its windows' share of its walls, roughly. */
    private static final double GLAZED = 0.3;
    /** How many places each way a tile's surface is looked at, to say how full it is. */
    private static final int LOOKED = 5;

    public List<Passing> blocks() {
        final List<Passing> blocks = new ArrayList<>();
        final Relief land = sited.relief();
        final Stack stack = new Stack(land);
        for (final TileAt at : stack.tiles()) {
            final Spot corner = stack.corner(at);
            blocks.add(new Passing(at.toString(), new Bounds(corner, corner.plus(new Spot(land.tile(), land.tile(),
                    land.tile()))), 1 - full(land, corner)));
        }
        for (final Sited.Plot plot : sited.plots()) {
            final Skeleton frame = sited.towers().skeleton(plot.stood());
            final Spot at = new Spot(plot.site().across(), plot.site().foot(), plot.site().along());
            blocks.add(new Passing(plot.name(), new Bounds(at.plus(new Spot(-frame.wide(), 0, -frame.deep())),
                    at.plus(new Spot(frame.wide(), frame.levels().getLast(), frame.deep()))), GLAZED));
            if (works && plot.filled().isPresent()) {
                final Bounds block = sited.block(plot);
                double solid = 0;
                for (final Bounds one : sited.solid(plot)) {
                    solid += (one.most().across() - one.least().across()) * (one.most().along() - one.least().along());
                }
                final double whole = (block.most().across() - block.least().across()) * (block.most().along()
                        - block.least().along());
                blocks.add(new Passing(plot.work(), new Bounds(block.least().plus(at), block.most().plus(at)),
                        Math.clamp(1 - solid / whole, 0, 1)));
            }
        }
        return blocks;
    }

    /** How much of a tile is ground, of one. */
    private double full(final Relief land, final Spot corner) {
        double sum = 0;
        for (int x = 0; x < LOOKED; x++) {
            for (int z = 0; z < LOOKED; z++) {
                final double high = land.high(corner.across() + (x + 0.5) * land.tile() / LOOKED, corner.along()
                        + (z + 0.5) * land.tile() / LOOKED);
                sum += Math.clamp((high - corner.up()) / land.tile(), 0, 1);
            }
        }
        return sum / (LOOKED * LOOKED);
    }
}
