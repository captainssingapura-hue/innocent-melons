package melons.innocent.grounds.walk;

import melons.innocent.core.faces.Patch;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;

/**
 * How a block drawn as high as its treetops ends: its woods come down to the ground outside it in a slope, as a wood
 * does at its edge. A face straight down there would be in the shade of the wood it is of, and look like a gap in the
 * land. Only where the next block is the ground is any of it seen; where that is as high as its treetops too, it is
 * under them.
 *
 * @param tops the land as high as its treetops, its points as far apart as the block's
 * @param land the ground
 */
record Verge(Relief tops, Relief land) {

    /** How far out it goes for so far down. */
    private static final double LEAN = 0.9;
    /** How far under the ground it ends, and how little of a wood is none, in centimetres. */
    private static final double UNDER = 100;
    private static final double NONE = 1;

    /** One point of a block's edge: where its wood's top is, and where it comes down to. */
    private record Point(Spot top, Spot foot, Spot facing, boolean wooded) {
    }

    /** The patches of it round a block, from {@code base}; none at the map's edge, nor where no wood stands. */
    List<Patch> round(final Block block, final Spot base) {
        final List<Patch> patches = new ArrayList<>();
        final double size = block.size();
        side(patches, base, new Spot(block.across(), 0, block.along()), new Spot(size, 0, 0), new Spot(0, 0, -1));
        side(patches, base, new Spot(block.across(), 0, block.along() + size), new Spot(size, 0, 0), new Spot(0, 0, 1));
        side(patches, base, new Spot(block.across(), 0, block.along()), new Spot(0, 0, size), new Spot(-1, 0, 0));
        side(patches, base, new Spot(block.across() + size, 0, block.along()), new Spot(0, 0, size), new Spot(1, 0, 0));
        return patches;
    }

    private void side(final List<Patch> patches, final Spot base, final Spot from, final Spot way, final Spot out) {
        if (Math.abs(from.across() * out.across() + from.along() * out.along()) >= (out.across() == 0 ? land.deep()
                : land.side()) / 2 - 1) {
            return;
        }
        final int points = (int) Math.round(way.across() + way.along()) / (int) Math.round(tops.apart());
        Point last = point(from, out);
        for (int point = 1; point <= points; point++) {
            final Point next = point(from.plus(way.times((double) point / points)), out);
            if (last.wooded || next.wooded) {
                patches.add(new Patch(List.of(last.foot.minus(base), next.foot.minus(base), next.top.minus(base),
                        last.top.minus(base)), List.of(last.facing, next.facing, next.facing, last.facing)));
            }
            last = next;
        }
    }

    private Point point(final Spot at, final Spot out) {
        final double high = tops.natural(at.across(), at.along());
        final double wood = high - land.natural(at.across(), at.along());
        final Spot top = new Spot(at.across(), high, at.along());
        final Spot down = top.plus(out.times(LEAN * wood));
        final double foot = Math.min(high, land.natural(down.across(), down.along()) - UNDER);
        return new Point(top, new Spot(down.across(), foot, down.along()), facing(at), wood > NONE);
    }

    /** Which way the treetops face there, so that the slope is as light as the wood it is the end of. */
    private Spot facing(final Spot at) {
        final double by = tops.apart() / 2;
        return new Spot((tops.natural(at.across() - by, at.along()) - tops.natural(at.across() + by, at.along())) / (2
                * by), 1, (tops.natural(at.across(), at.along() - by) - tops.natural(at.across(), at.along() + by)) / (2
                        * by)).unit();
    }
}
