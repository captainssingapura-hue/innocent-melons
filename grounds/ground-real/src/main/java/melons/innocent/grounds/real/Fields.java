package melons.innocent.grounds.real;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * What grows in a real place, as stand-ins put by the land-cover map: to each 10 m square it has as trees, one tree,
 * a little off its middle; to each of grass, shrub or wetland, a patch of that lying on the land; to each of crops, a
 * patch of rows of one crop, a field being all the squares of a block some 80 m each way, of one crop and its rows
 * one way. More of the trees are conifers the higher the land. The crops are those the valleys north of the Ao-Tai
 * ridge are said to grow, cabbage, lettuce, cauliflower and tomato, with maize and potato besides, in shares that are
 * chosen. All by chance worked out from where a square is, so the same grows every time. Nothing is put where the
 * land is too steep for it.
 *
 * @param place the place
 * @param cover the land-cover map
 * @param base  how high over the sea the land's base level is, in metres
 */
record Fields(Place place, LandCover cover, double base) {

    private static final double APART = 10;
    private static final double FIELD = 80;
    /** How far to either side the land's lie is measured, and how much upward it must face for a tree, and a patch. */
    private static final double ASIDE = 500;
    private static final double CLIFF = 0.5;
    private static final double STEEP = 0.62;
    /** Between which heights over the sea conifers go from a few of the trees to most. */
    private static final double LOW = 1_200;
    private static final double HIGH = 2_800;

    /** What grows, each where {@code high} says the land is. */
    List<Grown> grown(final DoubleBinaryOperator high) {
        return grown(0, (int) (place.wide() / APART) - 1, 0, (int) (place.deep() / APART) - 1, high);
    }

    /** What grows within {@code reach} of a spot, across or along, in centimetres: the same things, for there alone. */
    List<Grown> grown(final double across, final double along, final double reach, final DoubleBinaryOperator high) {
        final List<Grown> near = new ArrayList<>();
        for (final Grown one : grown(square(across - reach, place.wide()) - 1, square(across + reach, place.wide()) + 1,
                square(along - reach, place.deep()) - 1, square(along + reach, place.deep()) + 1, high)) {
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
                              final DoubleBinaryOperator high) {
        final List<Grown> grown = new ArrayList<>();
        final boolean mapped = cover.had(place.north(), place.east());
        for (int row = Math.max(0, south); mapped && row <= Math.min((int) (place.deep() / APART) - 1, north); row++) {
            for (int column = Math.max(0, west); column <= Math.min((int) (place.wide() / APART) - 1, east); column++) {
                squared(grown, high, column, row);
            }
        }
        return grown;
    }

    /** What grows in one square. */
    private void squared(final List<Grown> grown, final DoubleBinaryOperator high, final int column, final int row) {
        final double east = (column + 0.5) * APART - place.wide() / 2;
        final double north = (row + 0.5) * APART - place.deep() / 2;
        final long chance = chance(column, row);
        switch (cover.at(place.north(north), place.east(east))) {
            case TREES, MANGROVE -> tree(grown, high, (east + share(chance, 8) * 6 - 3) * 100, (north + share(chance,
                    16) * 6 - 3) * 100, chance);
            case GRASS, WETLAND -> patch(grown, high, east * 100, north * 100, Growing.GRASS, 0);
            case SHRUB -> patch(grown, high, east * 100, north * 100, Growing.SHRUBS, 0);
            case CROPS -> {
                final long field = chance((int) Math.floor(east / FIELD) + 7_919, (int) Math.floor(north / FIELD));
                patch(grown, high, east * 100, north * 100, crop(share(field, 8)), share(field, 24) < 0.5 ? 0 : 90);
            }
            default -> { }
        }
    }

    /** A tree at a spot, where the land is not too steep for one: a conifer the likelier the higher. */
    private void tree(final List<Grown> grown, final DoubleBinaryOperator high, final double across,
                      final double along, final long chance) {
        if (facing(high, across, along).up() >= CLIFF) {
            final double up = high.applyAsDouble(across, along);
            final double conifers = Math.clamp(0.12 + 0.75 * (base + up / 100 - LOW) / (HIGH - LOW), 0.12, 0.87);
            grown.add(new Grown(new Spot(across, up, along), new Spot(0, 1, 0), share(chance, 24) * 360, 0.75 + share(
                    chance, 32) * 0.55, share(chance, 40) < conifers ? Growing.CONIFER : share(chance, 48) < 0.4
                            ? Growing.PALE_BROADLEAF : Growing.BROADLEAF));
        }
    }

    /** A patch lying on the land at a spot, where the land is not too steep for it. */
    private void patch(final List<Grown> grown, final DoubleBinaryOperator high, final double across,
                       final double along, final Growing sort, final double turned) {
        final Spot facing = facing(high, across, along);
        if (facing.up() >= STEEP) {
            grown.add(new Grown(new Spot(across, high.applyAsDouble(across, along), along), facing, turned, 1, sort));
        }
    }

    /** Which crop a field has, by a share of one: the shares are chosen. */
    Growing crop(final double share) {
        return share < 0.30 ? Growing.CABBAGE : share < 0.45 ? Growing.LETTUCE : share < 0.55 ? Growing.CAULIFLOWER
                : share < 0.65 ? Growing.TOMATO : share < 0.85 ? Growing.MAIZE : Growing.POTATO;
    }

    /** Which way the land faces at a spot, by its heights a little to each side. */
    private Spot facing(final DoubleBinaryOperator high, final double across, final double along) {
        return new Spot((high.applyAsDouble(across - ASIDE, along) - high.applyAsDouble(across + ASIDE, along)) / (2
                * ASIDE), 1, (high.applyAsDouble(across, along - ASIDE) - high.applyAsDouble(across, along + ASIDE))
                        / (2 * ASIDE)).unit();
    }

    /** A number worked out from where a square is, the same every time and unlike its neighbours'. */
    private long chance(final int column, final int row) {
        long mixed = column * 0x9E3779B97F4A7C15L ^ row * 0xC2B2AE3D27D4EB4FL;
        mixed = (mixed ^ mixed >>> 31) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ mixed >>> 29) * 0x94D049BB133111EBL;
        return (mixed ^ mixed >>> 32) & Long.MAX_VALUE;
    }

    /** Eight bits of a chance from so far up it, as a share of one. */
    private double share(final long chance, final int from) {
        return (chance >>> from & 0xFF) / 255.0;
    }
}
