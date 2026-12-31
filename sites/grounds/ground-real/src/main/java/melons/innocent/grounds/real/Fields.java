package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.core.motion.Spot;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.grounds.core.Grown;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

/**
 * What grows in a real place, as stand-ins put by the land-cover map: to each 10 m square it has as trees, as many
 * and of such sorts as the place's woods are of ({@link Woodland}), each a little off the middle of its own part of the
 * square; and to every square what grows low there ({@link LowPlants}). All by chance worked out from where a square
 * is, so the same grows every time. Nothing is put where the land is too steep for it. Where palms are planted
 * ({@link Plantations}) a square has one of those, in rows, each row half a step on from the next: a hundred to a
 * hectare, where planters have 143, nine metres apart.
 *
 * @param place the place
 * @param cover the land-cover map
 * @param base  how high over the sea the land's base level is, in metres
 * @param canopy how high the trees are, where that is known; else each is about as high as its sort is
 * @param low   what grows low
 * @param palms where palms are planted, if that is known
 */
record Fields(Place place, CoverGrid cover, double base, Optional<Canopy> canopy, LowPlants low,
              Optional<Plantations> palms) {

    /** How high a tree is at least, where a wood is so thin that the map has it lower, in centimetres. */
    private static final double LEAST = 300;
    /** The trees of a wood are so much of its height, and so much more by chance: its tallest are what it reaches. */
    private static final double SHORTEST = 0.8;
    private static final double TALLER = 0.25;

    private static final double APART = 10;
    /** How far to either side the land's lie is measured, and how much upward it must face for a tree. */
    private static final double ASIDE = 500;
    private static final double CLIFF = 0.5;
    /** How far off the middle of its part of a square a tree may stand, of how wide the part is. */
    private static final double OFF = 0.3;

    /** What of all that grows is wanted. */
    private enum Wanted {
        TREES, LOW, ALL
    }

    /** Where nobody knows how high the trees are, and every bed bears what grows low. */
    Fields(final Place place, final CoverGrid cover, final double base) {
        this(place, cover, base, Optional.empty(), new LowPlants(place, cover, (across, along, high, upward) -> true,
                false), Optional.empty());
    }

    /** What grows, each where {@code high} says the land is. */
    List<Grown> grown(final DoubleBinaryOperator high) {
        return grown(0, (int) (place.wide() / APART) - 1, 0, (int) (place.deep() / APART) - 1, high, Wanted.ALL);
    }

    /** What grows within {@code reach} of a spot, across or along, in centimetres: the same things, for there alone. */
    List<Grown> grown(final double across, final double along, final double reach, final DoubleBinaryOperator high) {
        return near(across, along, reach, high, Wanted.ALL);
    }

    /** The trees among that. */
    List<Grown> trees(final double across, final double along, final double reach, final DoubleBinaryOperator high) {
        return near(across, along, reach, high, Wanted.TREES);
    }

    /** And what grows low among it. */
    List<Grown> low(final double across, final double along, final double reach, final DoubleBinaryOperator high) {
        return near(across, along, reach, high, Wanted.LOW);
    }

    private List<Grown> near(final double across, final double along, final double reach,
                             final DoubleBinaryOperator high, final Wanted wanted) {
        final List<Grown> near = new ArrayList<>();
        for (final Grown one : grown(square(across - reach, place.wide()) - 1, square(across + reach, place.wide()) + 1,
                square(along - reach, place.deep()) - 1, square(along + reach, place.deep()) + 1, high, wanted)) {
            if (Math.abs(one.foot().across() - across) <= reach && Math.abs(one.foot().along() - along) <= reach) {
                near.add(one);
            }
        }
        return near;
    }

    /** Which square a spot so far from the middle is in, of a place so many metres through. */
    private int square(final double far, final double through) {
        return (int) Math.floor((far / 100 + through / 2) / APART);
    }

    /** What grows in the squares of some columns and rows, as many of them as the place has. */
    private List<Grown> grown(final int west, final int east, final int south, final int north,
                              final DoubleBinaryOperator high, final Wanted wanted) {
        final List<Grown> grown = new ArrayList<>();
        final boolean mapped = cover.known();
        for (int row = Math.max(0, south); mapped && row <= Math.min((int) (place.deep() / APART) - 1, north); row++) {
            for (int column = Math.max(0, west); column <= Math.min((int) (place.wide() / APART) - 1, east); column++) {
                if (wanted != Wanted.LOW) {
                    wooded(grown, high, column, row);
                }
                if (wanted != Wanted.TREES) {
                    low.squared(grown, high, column, row);
                }
            }
        }
        return grown;
    }

    /** The trees of one square, where it has trees. */
    private void wooded(final List<Grown> grown, final DoubleBinaryOperator high, final int column, final int row) {
        final Cover here = cover.at(place.north((row + 0.5) * APART - place.deep() / 2), place.east((column + 0.5)
                * APART - place.wide() / 2));
        if (here == Cover.TREES && palms.filter(known -> known.at(place.north((row + 0.5) * APART - place.deep() / 2),
                place.east((column + 0.5) * APART - place.wide() / 2))).isPresent()) {
            planted(grown, high, column, row);
            return;
        }
        final Woodland woods = place.covering().woods();
        final int aside = woods.aside();
        final double part = APART / aside;
        for (int one = 0; (here == Cover.TREES || here == Cover.MANGROVE) && one < aside * aside; one++) {
            final Chance chance = new Chance(column * aside + one % aside, row * aside + one / aside);
            if (chance.share(56) <= woods.stands()) {
                final double east = column * APART + (one % aside + 0.5) * part - place.wide() / 2;
                final double north = row * APART + (one / aside + 0.5) * part - place.deep() / 2;
                final double off = OFF * part;
                tree(grown, high, (east + chance.share(8) * 2 * off - off) * 100, (north + chance.share(16) * 2 * off
                        - off) * 100, chance, Optional.empty());
            }
        }
    }

    /** The palm of one square: in line with those of its row. */
    private void planted(final List<Grown> grown, final DoubleBinaryOperator high, final int column, final int row) {
        final double on = row % 2 == 0 ? 0.25 : 0.75;
        tree(grown, high, ((column + on) * APART - place.wide() / 2) * 100, ((row + 0.5) * APART - place.deep() / 2)
                * 100, new Chance(column, row), Optional.of(Growing.OIL_PALM));
    }

    /** A tree at a spot, where the land is not too steep for one: what is planted, or a sort its woods have so high. */
    private void tree(final List<Grown> grown, final DoubleBinaryOperator high, final double across,
                      final double along, final Chance chance, final Optional<Growing> planted) {
        if (facing(high, across, along).up() >= CLIFF) {
            final double up = high.applyAsDouble(across, along);
            final Growing sort = planted.orElseGet(() -> place.covering().woods().sort(base + up / 100, chance));
            final double sized = canopy.map(trees -> Math.max(LEAST, trees.tree(across, along)) * (SHORTEST + TALLER
                    * chance.share(32)) / sort.high()).orElse(0.75 + chance.share(
                            32) * 0.55);
            grown.add(new Grown(new Spot(across, up, along), new Spot(0, 1, 0), chance.share(24) * 360, sized, sort));
        }
    }

    /** Which way the land faces at a spot, by its heights a little to each side. */
    private Spot facing(final DoubleBinaryOperator high, final double across, final double along) {
        return new Spot((high.applyAsDouble(across - ASIDE, along) - high.applyAsDouble(across + ASIDE, along)) / (2
                * ASIDE), 1, (high.applyAsDouble(across, along - ASIDE) - high.applyAsDouble(across, along + ASIDE))
                        / (2 * ASIDE)).unit();
    }
}
