package melons.innocent.demos.minimap;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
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
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.tenancies.lettings.Throughout;
import melons.innocent.towers.core.Storeys;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The village's centre: one row of shop houses, a shop to each bay under one of the invented brands and flats over,
 * fronting south on a level yard paved with stone, with a few lamps about it and a few cars left on it. It is where
 * the village lies most nearly level with houses on every side. The yard is the row's own earthwork reaching on before
 * its front, its top at the highest the land comes under it, so the land is cut nowhere and it is stepped up onto.
 *
 * @param natural the land as it lies
 * @param kind    what the row is a building of
 */
record Centre(Relief natural, ShopHouse kind) {

    /** Where its middle is, and how far it reaches from there, across and along, in centimetres. */
    private static final double ACROSS = -23_000;
    private static final double ALONG = 8_000;
    private static final double WIDE = 1_600;
    private static final double LONG = 1_700;
    /** The row: how many bays, how wide each, how deep, and how far its earthwork reaches round it. */
    private static final int BAYS = 6;
    private static final double BAY = 450;
    private static final double DEEP = 1_200;
    private static final double ROUND = WIDE - BAYS * BAY / 2;
    private static final double GROWN = 20;
    private static final String ROW = "the village's shops";
    /** How far in from the yard's edge its lamps stand, and its cars, and how far apart those are. */
    private static final double IN = 150;
    private static final double PARKED = 420;
    private static final double APART = 310;
    private static final double LOOKED = 100;
    private static final double ROUNDED = 5;

    /** The ground all of it takes. */
    Oblong ground() {
        return new Oblong(ACROSS, ALONG, WIDE, LONG);
    }

    /** The level of the yard: the highest the land comes under it. */
    double level() {
        double most = -Double.MAX_VALUE;
        for (double x = -WIDE; x <= WIDE; x += LOOKED) {
            for (double z = -LONG; z <= LONG; z += LOOKED) {
                most = Math.max(most, natural.high(ACROSS + x, ALONG + z));
            }
        }
        return Math.ceil(most / ROUNDED) * ROUNDED;
    }

    /** The row, at the north end of its yard. */
    Sited.Asked asked() {
        return new Sited.Asked(kind.existence(ROW, Map.of(kind.row(), new Row(BAYS, BAY, DEEP), kind.storeys(),
                new Storeys(3, 420, 300), kind.finish(), new Finish.Painted(0.86, 0.80, 0.68))), "the shops at the"
                        + " village's centre", ACROSS, ALONG + LONG - ROUND - DEEP / 2, Optional.of(new Filled.Earth(
                                GROWN, ROUND, new Cover(new Materials.DressedStone()), 0, 2 * LONG - 2 * ROUND - DEEP)),
                OptionalDouble.of(level()), new Facing(0, -1));
    }

    /** A shop to each bay and a flat to each over it. */
    Lettings lettings() {
        final Brands brands = new Brands();
        final List<Brand> shops = List.of(brands.convenience().getFirst(), brands.stalls().get(0), brands.tea()
                .getFirst(), brands.stalls().get(1), brands.coffee().getFirst(), brands.outdoor().getFirst());
        return new Lettings(new Throughout(ROW, BAYS, 3, shops.stream().map(brand -> brand.design().signage()).toList(),
                true).all());
    }

    /** A lamp at each corner of the yard before the row, each reaching in over it. */
    Furniture lamps() {
        final StreetLamp lamp = new StreetLamp();
        final List<Furniture.Standing> all = new ArrayList<>();
        final double before = ALONG + LONG - 2 * ROUND - DEEP;
        for (final int side : new int[] {-1, 1}) {
            for (final boolean far : new boolean[] {true, false}) {
                all.add(new Furniture.Standing(lamp.one("the village yard's lamp " + (all.size() + 1), far ? 1 : -1),
                        "a lamp on the village's yard", ACROSS + side * (WIDE - IN), far ? ALONG - LONG + IN : before,
                        level()));
            }
        }
        return new Furniture(lamp, all);
    }

    /** The cars left on the yard, side by side along its south edge, one the other way about. */
    ParkedCars cars() {
        final List<ParkedCars.Car> all = new ArrayList<>();
        for (int car = 0; car < 3; car++) {
            all.add(new ParkedCars.Car("a car on the village's yard " + (car + 1), new Frame(new Spot(ACROSS + (car - 1)
                    * APART, level(), ALONG - LONG + PARKED), car == 1 ? -90 : 90), ParkedCars.Paint.values()[car]));
        }
        return new ParkedCars(all);
    }
}
