package melons.innocent.demos.basemap;

import melons.innocent.furniture.StreetLamp;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Sited;
import melons.innocent.shophouses.core.Arcade;
import melons.innocent.shophouses.core.Finish;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.tenancies.brands.Brand;
import melons.innocent.tenancies.brands.Brands;
import melons.innocent.tenancies.core.Signage;
import melons.innocent.tenancies.lettings.Letting;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.towers.core.Storeys;
import melons.innocent.towers.core.Tower;

import java.util.ArrayList;
import java.util.List;

/**
 * A town on the base map, on the level ground south-east of the dry river's channel where it comes into the basin:
 * three short streets of shop houses stepped along the channel, each some 150 m clear of its middle line, and twelve
 * towers east of them, the further from the water the taller. Every row is let throughout under the invented brands
 * or a plain trade's board; lamps stand along every street. All in centimetres on the map.
 *
 * @param natural the land as it lies
 * @param rows    the rows' kind of building
 * @param tower   the towers' kind of building
 */
record Town(Relief natural, ShopHouse rows, Tower tower) {

    /** The streets, the nearest the basin first. */
    List<TownStreet> streets() {
        final Brands brands = new Brands();
        return List.of(
                new TownStreet("the lower street", natural, rows, -79_000, -104_000, List.of(
                        new Terrace("north", "tea", 6, new Storeys(3, 420, 300), new Arcade.None(),
                                new Finish.Painted(0.86, 0.62, 0.44), false, signage(brands.tea())),
                        new Terrace("north", "coffee", 5, new Storeys(4, 420, 300), new Arcade.Walk(300),
                                new Finish.Brick(), true, signage(brands.coffee())),
                        new Terrace("south", "stalls", 5, new Storeys(2, 420, 300), new Arcade.Walk(240),
                                new Finish.Brick(), false, signage(brands.stalls())),
                        new Terrace("south", "trades", 4, new Storeys(3, 420, 300), new Arcade.None(),
                                new Finish.Painted(0.72, 0.80, 0.86), true, trades(0, 4)))),
                new TownStreet("the middle street", natural, rows, -70_500, -95_000, List.of(
                        new Terrace("north", "convenience", 4, new Storeys(3, 420, 300), new Arcade.None(),
                                new Finish.Painted(0.66, 0.82, 0.70), true, signage(brands.convenience())),
                        new Terrace("north", "trades", 6, new Storeys(5, 420, 300), new Arcade.Walk(300),
                                new Finish.Painted(0.90, 0.86, 0.74), true, trades(4, 6)),
                        new Terrace("south", "food", 3, new Storeys(2, 420, 300), new Arcade.None(),
                                new Finish.Painted(0.62, 0.74, 0.82), false, signage(brands.food())),
                        new Terrace("south", "market", 6, new Storeys(4, 420, 300), new Arcade.None(),
                                new Finish.Brick(), false, trades(10, 6)))),
                new TownStreet("the upper street", natural, rows, -61_500, -86_000, List.of(
                        new Terrace("north", "houses", 5, new Storeys(4, 420, 300), new Arcade.Walk(300),
                                new Finish.Painted(0.80, 0.70, 0.60), true, trades(16, 5)),
                        new Terrace("north", "corner", 3, new Storeys(3, 420, 300), new Arcade.None(),
                                new Finish.Brick(), false, signage(brands.coffee().subList(2, 5))),
                        new Terrace("south", "tea", 4, new Storeys(3, 420, 300), new Arcade.Walk(240),
                                new Finish.Painted(0.74, 0.74, 0.72), false, signage(brands.tea().subList(2, 6))),
                        new Terrace("south", "trades", 6, new Storeys(4, 420, 300), new Arcade.None(),
                                new Finish.Painted(0.78, 0.45, 0.32), true, trades(21, 6)))));
    }

    private List<Signage> signage(final List<Brand> brands) {
        return brands.stream().map(brand -> brand.design().signage()).toList();
    }

    /** {@code count} plain trades' boards, from the {@code first}: a trade's name on a board of its own colour. */
    private List<Signage> trades(final int first, final int count) {
        final List<String> names = List.of("BAKERY", "PHARMACY", "NOODLES", "BOOKS", "FLOWERS", "HARDWARE",
                "TAILOR", "DUMPLINGS", "OPTICIAN", "BARBER", "TEA HOUSE", "HOTPOT", "STATIONERY", "FRUIT",
                "LAUNDRY", "BUTCHER", "BICYCLES", "CLINIC", "PHOTOS", "SHOES", "TOYS", "RICE", "KEYS", "BANK",
                "POST", "WINE", "TOOLS");
        final double[][] boards = {{0.55, 0.12, 0.10}, {0.10, 0.45, 0.25}, {0.12, 0.22, 0.50}, {0.85, 0.80, 0.70},
            {0.20, 0.20, 0.22}, {0.70, 0.45, 0.12}};
        final List<Signage> all = new ArrayList<>();
        for (int one = first; one < first + count; one++) {
            final double[] board = boards[one % boards.length];
            all.add(new Signage(new Signs.Board(names.get(one % names.size()), board[0], board[1], board[2])));
        }
        return all;
    }

    /** Every row of every street and every tower, as each is asked to stand. */
    List<Sited.Asked> asked() {
        final List<Sited.Asked> all = new ArrayList<>();
        streets().forEach(street -> all.addAll(street.asked()));
        all.addAll(new TownTowers(tower).asked());
        return all;
    }

    /** What is let in the rows. */
    Lettings lettings() {
        return new Lettings(streets().stream().flatMap(street -> street.lettings().stream()).toList());
    }

    /** The lamps along every street. */
    Furniture lamps() {
        final StreetLamp lamp = new StreetLamp();
        final List<Furniture.Standing> all = new ArrayList<>();
        streets().forEach(street -> all.addAll(street.lamps(lamp)));
        return new Furniture(lamp, all);
    }

    /** Every letting's address, for checking that none is said twice. */
    List<String> addresses() {
        return lettings().all().stream().map(Letting::address).toList();
    }
}
