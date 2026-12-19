package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What of some flat pieces is above a land as nature left it, cut to the very line where they come to it: what is seen
 * of earth that is banked up on it. All in the land's frame.
 */
public record Above(Relief land) {

    public List<Flat> of(final List<Flat> flats) {
        return flats.stream().flatMap(flat -> of(flat).stream()).toList();
    }

    private List<Flat> of(final Flat flat) {
        final Bounds round = flat.round();
        final List<Flat> seen = new ArrayList<>();
        for (int x = at(round.least().across(), land.side()); x <= at(round.most().across(), land.side()); x++) {
            for (int z = at(round.least().along(), land.deep()); z <= at(round.most().along(), land.deep()); z++) {
                final Spot first = point(x, z);
                final Spot opposite = point(x + 1, z + 1);
                seen.addAll(over(flat, new Flat(List.of(first, point(x + 1, z), opposite))));
                seen.addAll(over(flat, new Flat(List.of(first, opposite, point(x, z + 1)))));
            }
        }
        return seen;
    }

    private int at(final double far, final double whole) {
        return (int) Math.floor((far + whole / 2) / land.apart());
    }

    /** One of the points the land's surface is made from. */
    private Spot point(final int column, final int row) {
        final double across = column * land.apart() - land.side() / 2;
        final double along = row * land.apart() - land.deep() / 2;
        return new Spot(across, land.natural(across, along), along);
    }

    /** As much of a piece as is over {@code ground}, one flat piece of the land, and above it. */
    private List<Flat> over(final Flat flat, final Flat ground) {
        final Clip clip = new Clip();
        final Plane under = ground.plane();
        List<Spot> left = flat.corners();
        for (int corner = 0; corner < ground.corners().size(); corner++) {
            final int side = corner;
            left = clip.part(left, spot -> ground.within(side, spot.across(), spot.along()));
        }
        left = clip.part(left, spot -> spot.up() - under.high(spot.across(), spot.along()));
        return clip.any(left) ? List.of(new Flat(left)) : List.of();
    }
}
