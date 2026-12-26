package melons.innocent.demos.minimap;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.furniture.StreetLamp;
import melons.innocent.grounds.core.Facing;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.villages.Oblong;
import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Sited;
import melons.innocent.shophouses.core.Finish;
import melons.innocent.shophouses.core.Row;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.tenancies.brands.Brand;
import melons.innocent.tenancies.brands.Brands;
import melons.innocent.tenancies.core.FastFood;
import melons.innocent.tenancies.lettings.Letting;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.tenancies.lettings.Throughout;
import melons.innocent.towers.core.Storeys;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The village's centre: two rows of shop houses fronting each other across the village's road, where the village lies
 * most nearly level with houses on every side. In the row on the north there is a shop to each bay and a flat to each
 * over it; in the one on the south the standard restaurant over three bays and two storeys, and shops and flats in the
 * rest. Each row stands on an earthwork of its own, paved with stone up to the road's kerb, the yard before the north
 * row twice as deep as the pavement before the south; both tops are at the highest the land comes under either, so the
 * land is cut for neither. Lamps stand along both kerbs.
 *
 * @param natural the land as it lies
 * @param kind    what the rows are buildings of
 */
record Centre(Relief natural, ShopHouse kind) {

    /** Where its middle is across, and how far it reaches from there, in centimetres. */
    private static final double ACROSS = -23_000;
    private static final double WIDE = 1_600;
    /** Where the front of either row is, along the map. */
    private static final double NORTH = 8_250;
    private static final double SOUTH = 6_450;
    /** The rows: how many bays, how wide each, how deep, and how far their earthworks reach round them. */
    private static final int BAYS = 6;
    private static final double BAY = 450;
    private static final double DEEP = 1_200;
    private static final double ROUND = 250;
    private static final double GROWN = 20;
    private static final int STOREYS = 3;
    static final String SHOPS = "the village's shops";
    static final String ACROSS_THE_STREET = "the shops across the street";
    static final String RESTAURANT = "McDaniels in the village";
    /** The road's kerb, which the paving comes up to; how high its top is over the road; how far behind lamps are. */
    static final double KERB = 15;
    static final double HIGH = 10;
    private static final double BEHIND = 60;
    private static final double LOOKED = 100;
    private static final double ROUNDED = 5;

    /** The road's edge on one side of its middle. */
    private double edge(final int side) {
        return VillageRoad.MIDDLE * 100 + side * (VillageRoad.HALF + KERB);
    }

    /** The ground each row takes, its paving with it. */
    List<Oblong> ground() {
        final double north = NORTH + DEEP + ROUND;
        final double south = SOUTH - DEEP - ROUND;
        return List.of(new Oblong(ACROSS, (north + edge(1)) / 2, WIDE, (north - edge(1)) / 2), new Oblong(ACROSS, (south
                + edge(-1)) / 2, WIDE, (edge(-1) - south) / 2));
    }

    /** The level of the paving: the highest the land comes under either row. */
    double level() {
        final double most = ground().stream().flatMap(one -> one.spots(LOOKED).stream()).mapToDouble(spot -> natural
                .high(spot.across(), spot.along())).max().orElseThrow();
        return Math.ceil(most / ROUNDED) * ROUNDED;
    }

    /** How high the road's top is between the rows: a kerb under the paving. */
    double road() {
        return level() - HIGH;
    }

    List<Sited.Asked> asked() {
        final Cover paved = new Cover(new Materials.DressedStone());
        return List.of(row(SHOPS, new Finish.Painted(0.86, 0.80, 0.68), NORTH + DEEP / 2, new Filled.Earth(GROWN, ROUND,
                paved, 0, NORTH - ROUND - edge(1)), new Facing(0, -1)), row(ACROSS_THE_STREET, new Finish.Painted(0.72,
                        0.52, 0.40), SOUTH - DEEP / 2, new Filled.Earth(GROWN, ROUND, paved, 0, edge(-1) - SOUTH
                                - ROUND), new Facing()));
    }

    private Sited.Asked row(final String name, final Finish finish, final double along, final Filled filled,
                            final Facing facing) {
        return new Sited.Asked(kind.existence(name, Map.of(kind.row(), new Row(BAYS, BAY, DEEP), kind.storeys(),
                new Storeys(STOREYS, 420, 300), kind.finish(), finish)), "a row on the village street", ACROSS, along,
                Optional.of(filled), OptionalDouble.of(level()), facing);
    }

    /** A shop to each bay and a flat to each over it, but for the restaurant over three bays and two storeys. */
    Lettings lettings() {
        final Brands brands = new Brands();
        final List<Letting> all = new ArrayList<>(through(SHOPS, true, List.of(brands.convenience().getFirst(), brands
                .stalls().get(0), brands.tea().getFirst(), brands.stalls().get(1), brands.coffee().getFirst(), brands
                        .outdoor().getFirst())).all());
        all.addAll(through(ACROSS_THE_STREET, false, List.of(brands.stalls().get(2), brands.tea().get(1), brands.food()
                .getFirst())).around(List.of(new Letting(ACROSS_THE_STREET, 0, 3, 0, 2, RESTAURANT, new FastFood(brands
                        .restaurants().getFirst().design().signage())))));
        return new Lettings(all);
    }

    private Throughout through(final String row, final boolean balconies, final List<Brand> shops) {
        return new Throughout(row, BAYS, STOREYS, shops.stream().map(brand -> brand.design().signage()).toList(),
                balconies);
    }

    /** Lamps along both kerbs, those on the one side between those on the other, each reaching out over the road. */
    Furniture lamps() {
        final StreetLamp lamp = new StreetLamp();
        final List<Furniture.Standing> all = new ArrayList<>();
        for (int k = 0; k < 5; k++) {
            final int side = k % 2 == 0 ? 1 : -1;
            all.add(new Furniture.Standing(lamp.one("the village street's lamp " + (k + 1), -side), "a street lamp",
                    ACROSS + (k - 2) * 650, edge(side) + side * BEHIND, level()));
        }
        return new Furniture(lamp, all);
    }
}
