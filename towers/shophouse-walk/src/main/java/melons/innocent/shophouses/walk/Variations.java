package melons.innocent.shophouses.walk;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.shophouses.core.Arcade;
import melons.innocent.shophouses.core.Finish;
import melons.innocent.shophouses.core.Row;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.tenancies.core.Colour;
import melons.innocent.tenancies.core.Sign;
import melons.innocent.tenancies.core.Signage;
import melons.innocent.tenancies.core.Wording;
import melons.innocent.shophouses.core.Walls;
import melons.innocent.tenancies.core.FastFood;
import melons.innocent.tenancies.lettings.Letting;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.tenancies.lettings.Tenants;
import melons.innocent.tenancies.lettings.Throughout;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Storeys;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Rows of shop houses in their variations, each differing from the usual row in what its line of the grid is
 * about: how many storeys; its arcade and how deep; its finish; how many bays it has and how large; and how its shear
 * walls run. Each row is structure alone, and every unit of it is let: a plain shop in each bay of its ground storey
 * and a flat in each over it, but for a two-storey restaurant let in two rows over three bays and over two. Their
 * fronts face the walk's start. A row is given only what differs: the rest is as usual.
 */
public record Variations(ShopHouse kind) {

    /** How far apart the rows stand, across and along. */
    private static final double ACROSS = 5_600;
    private static final double ALONG = 4_200;

    public Variations() {
        this(new ShopHouse());
    }

    /** Each row as it is asked, before it is told which of its floors are left out. */
    private List<Matrix.Stood> asked() {
        final List<Matrix.Stood> all = new ArrayList<>();
        for (int storeys = 2; storeys <= 6; storeys++) {
            all.add(one(all, 0, "storeys", storeys + " storeys", Map.of(kind.storeys(), new Storeys(storeys, 420,
                    300))));
        }
        all.add(one(all, 1, "arcade", "no arcade", Map.of()));
        all.add(one(all, 1, "arcade", "an arcade 2.4 m deep", Map.of(kind.arcade(), new Arcade.Walk(240))));
        all.add(one(all, 1, "arcade", "an arcade 3.6 m deep", Map.of(kind.arcade(), new Arcade.Walk(360))));
        all.add(one(all, 1, "arcade", "an arcade, a restaurant in it", Map.of(kind.arcade(), new Arcade.Walk(300))));
        all.add(one(all, 2, "finish", "brick", Map.of(kind.finish(), new Finish.Brick())));
        all.add(one(all, 2, "finish", "terracotta render", Map.of(kind.finish(), new Finish.Painted(0.78, 0.45,
                0.32))));
        all.add(one(all, 2, "finish", "pale blue render", Map.of(kind.finish(), new Finish.Painted(0.62, 0.74,
                0.82))));
        all.add(one(all, 3, "size", "three wide bays", Map.of(kind.row(), new Row(3, 600, 1_200))));
        all.add(one(all, 3, "size", "four bays, shallow", Map.of(kind.row(), new Row(4, 450, 900))));
        all.add(one(all, 3, "size", "eight narrow bays", Map.of(kind.row(), new Row(8, 400, 1_200))));
        all.add(one(all, 3, "size", "five bays, deep", Map.of(kind.row(), new Row(5, 500, 1_500))));
        all.add(one(all, 4, "walls", "walls the whole depth", Map.of(kind.walls(), new Walls.Through())));
        all.add(one(all, 4, "walls", "walls from 4 m back", Map.of(kind.walls(), new Walls.Back(400))));
        all.add(one(all, 4, "walls", "walls with openings, a restaurant", Map.of()));
        return all;
    }

    /** What is let in them all. */
    public Lettings lettings() {
        final List<Letting> all = new ArrayList<>();
        final List<Letting> restaurants = List.of(new Letting("arcade 4", 0, 3, 0, 2, "the restaurant in the"
                + " arcade", new FastFood(new Signage(new Sign.LitBox(new Wording("Burger Hall", "汉堡堂"),
                new Colour(0.78, 0.06, 0.05), new Colour(1, 1, 1), new Colour(1, 0.85, 0.2), new Colour(0.1, 0.1,
                0.1))))), new Letting("walls 3", 2, 2, 0, 2, "the restaurant between the walls", new FastFood(
                new Signage(new Signs.Board("FRIED CHICKEN", 0.76, 0.06, 0.1)))));
        for (final Matrix.Stood one : asked()) {
            final String name = one.existence().id().address();
            final Row laid = (Row) one.existence().given().getOrDefault(kind.row(), new Row(6, 450, 1_200));
            final Storeys high = (Storeys) one.existence().given().getOrDefault(kind.storeys(), new Storeys(4, 420,
                    300));
            all.addAll(new Throughout(name, laid.bays(), high.count(), boards(), one.row().equals("finish"))
                    .around(restaurants.stream().filter(it -> it.host().equals(name)).toList()));
        }
        return new Lettings(all);
    }

    /** Each row as it stands, told which of its floors are left out for what is let in it. */
    public List<Matrix.Stood> stood() {
        final Lettings lettings = lettings();
        return asked().stream().map(one -> new Matrix.Stood(lettings.opened(one.existence(), List.<Generic>of(kind)),
                one.row(), one.said(), one.across(), one.along())).toList();
    }

    /** Every tenancy let in them. */
    public Tenants tenants() {
        return lettings().let(List.<Generic>of(kind), stood().stream().map(Matrix.Stood::existence).toList());
    }

    private List<Signage> boards() {
        return Stream.of(new Signs.Board("BAKERY", 0.72, 0.12, 0.10), new Signs.Board("TEA", 0.10, 0.30, 0.55),
                new Signs.Board("NOODLES", 0.95, 0.80, 0.25), new Signs.Board("HARDWARE", 0.12, 0.42, 0.25),
                new Signs.Board("BOOKS", 0.90, 0.90, 0.86), new Signs.Board("PHONES", 0.15, 0.15, 0.17),
                new Signs.Board("FRUIT", 0.2, 0.6, 0.2), new Signs.Board("LAUNDRY", 0.3, 0.5, 0.8)).map(Signage::new)
                .toList();
    }

    private Matrix.Stood one(final List<Matrix.Stood> before, final int row, final String called, final String said,
                             final Map<Attribute, ValueObject> given) {
        final int column = (int) before.stream().filter(other -> other.row().equals(called)).count();
        final Existence existence = kind.existence(called + " " + (column + 1), given);
        return new Matrix.Stood(existence, called, said, (column - 2) * ACROSS, row * ALONG);
    }
}
