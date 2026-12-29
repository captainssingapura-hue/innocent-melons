package melons.innocent.grounds.real;

import melons.innocent.core.motion.Spot;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.grounds.core.Grown;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * What grows low in a real place, by the land-cover map, one 10 m square of it at a time. Crops have a patch to a
 * square, a field being all the squares of a block some 80 m each way, of one crop and its rows one way, a patch
 * here and there end for end, so that no two side by side need be alike; the crops are
 * those the valleys north of the Ao-Tai ridge are said to grow, cabbage, lettuce, cauliflower and tomato, with maize
 * and potato besides, in shares that are chosen. What grows wild has four patches to a square, less one here and there:
 * grass where there is grass, with flowers in some meadows; bushes and grass where there is shrub; what stands under
 * trees where there are trees; and bushes on both sides of a wood's edge. Nothing lies where the land is too steep for
 * it or its bed bears nothing.
 *
 * @param place the place
 * @param cover the land-cover map
 * @param bed   where the land bears anything low
 * @param bare  whether the woods are bare, as in winter: nothing stands under them then and nothing flowers
 */
record LowPlants(Place place, LandCover cover, Bed bed, boolean bare) {

    /** Whether the land bears anything low at a spot of it, so high and facing so much upward. */
    interface Bed {

        boolean bears(double across, double along, double high, double upward);
    }

    private static final double APART = 10;
    private static final double FIELD = 80;
    /** How many squares a meadow is, each way: flowers are in some and not in others. */
    private static final int MEADOW = 4;
    private static final double STEEP = 0.62;
    /** What share of the ground there is bare of anything low: on open land, and under trees. */
    private static final double OPEN = 0.08;
    private static final double SHADED = 0.35;
    /** What share of the patches along a wood's edge are bushes, and of those where the map has shrub. */
    private static final double EDGE = 0.4;
    private static final double SHRUB = 0.5;
    /** What share of the meadows have flowers, and of the patches of one that has. */
    private static final double FLOWERY = 0.3;
    private static final double FLOWERS = 0.55;

    /** What grows low in the square in a column and a row, each where {@code high} says the land is. */
    void squared(final List<Grown> grown, final DoubleBinaryOperator high, final int column, final int row) {
        final double east = (column + 0.5) * APART - place.wide() / 2;
        final double north = (row + 0.5) * APART - place.deep() / 2;
        if (at(east, north) == Cover.CROPS) {
            final Chance field = new Chance((int) Math.floor(east / FIELD) + 7_919, (int) Math.floor(north / FIELD));
            patch(grown, high, east * 100, north * 100, crop(field.share(8)), (field.share(24) < 0.5
                    ? 0 : 90) + (new Chance(column, row + 32_452_843).share(8) < 0.5 ? 0 : 180));
            return;
        }
        final boolean flowery = !bare && new Chance(Math.floorDiv(column, MEADOW) + 104_729, Math.floorDiv(row, MEADOW))
                .share(8) < FLOWERY;
        for (int quarter = 0; quarter < 4; quarter++) {
            wild(grown, high, east + (quarter % 2 - 0.5) * APART / 2, north + (quarter / 2 - 0.5) * APART / 2, flowery,
                    new Chance(2 * column + quarter % 2, 2 * row + quarter / 2 + 15_485_863));
        }
    }

    private Cover at(final double east, final double north) {
        return cover.at(place.north(north), place.east(east));
    }

    /** One patch of what nobody tends, by what the map has at its very spot and to each side of it. */
    private void wild(final List<Grown> grown, final DoubleBinaryOperator high, final double east, final double north,
                      final boolean flowery, final Chance chance) {
        final Cover here = at(east, north);
        final boolean wooded = wooded(here);
        final boolean open = here == Cover.GRASS || here == Cover.WETLAND || here == Cover.SHRUB;
        if (!open && !wooded || wooded && bare || chance.share(8) < (wooded ? SHADED : OPEN)) {
            return;
        }
        final boolean edge = !bare && (wooded(at(east - APART, north)) != wooded || wooded(at(east + APART, north))
                != wooded || wooded(at(east, north - APART)) != wooded || wooded(at(east, north + APART)) != wooded);
        patch(grown, high, east * 100, north * 100, sort(here, edge, flowery, chance.share(16)), 90 * (int) (chance
                .share(24) * 3.99));
    }

    private boolean wooded(final Cover there) {
        return there == Cover.TREES || there == Cover.MANGROVE;
    }

    private Growing sort(final Cover here, final boolean edge, final boolean flowery, final double share) {
        if (here == Cover.SHRUB ? share < SHRUB : edge && share < EDGE) {
            return Growing.SHRUBS;
        }
        if (wooded(here)) {
            return Growing.UNDERGROWTH;
        }
        return flowery && 1 - share < FLOWERS ? Growing.FLOWERS : Growing.GRASS;
    }

    /** A patch lying on the land at a spot, where the land is not too steep for it and bears it. */
    private void patch(final List<Grown> grown, final DoubleBinaryOperator high, final double across,
                       final double along, final Growing sort, final double turned) {
        final double aside = sort.aside();
        final Spot facing = new Spot((high.applyAsDouble(across - aside, along) - high.applyAsDouble(across + aside,
                along)) / (2 * aside), 1, (high.applyAsDouble(across, along - aside) - high.applyAsDouble(across, along
                        + aside)) / (2 * aside)).unit();
        final double up = high.applyAsDouble(across, along);
        if (facing.up() >= STEEP && bed.bears(across, along, up, facing.up())) {
            grown.add(new Grown(new Spot(across, up, along), facing, turned, 1, sort));
        }
    }

    /** Which crop a field has, by a share of one: the shares are chosen. */
    Growing crop(final double share) {
        return share < 0.30 ? Growing.CABBAGE : share < 0.45 ? Growing.LETTUCE : share < 0.55 ? Growing.CAULIFLOWER
                : share < 0.65 ? Growing.TOMATO : share < 0.85 ? Growing.MAIZE : Growing.POTATO;
    }
}
