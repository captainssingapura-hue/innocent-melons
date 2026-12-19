package melons.innocent.shophouses.walk;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.shophouses.core.Arcade;
import melons.innocent.shophouses.core.Finish;
import melons.innocent.shophouses.core.Row;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Shopfront;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.shophouses.core.Upper;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Storeys;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Rows of shop houses in their variations, each differing from the usual row in what its line of the grid is
 * about: how many storeys; its arcade and how deep; its finish and how the flats front the street; and how many
 * shops it has and how large. Their fronts face the walk's start. A row is given only what differs: the rest is as
 * usual.
 */
public record Variations(ShopHouse kind) {

    /** How far apart the rows stand, across and along. */
    private static final double ACROSS = 5_600;
    private static final double ALONG = 4_200;

    public Variations() {
        this(new ShopHouse());
    }

    public List<Matrix.Stood> stood() {
        final List<Matrix.Stood> all = new ArrayList<>();
        for (int storeys = 2; storeys <= 6; storeys++) {
            all.add(one(all, 0, "storeys", storeys + " storeys", Map.of(kind.storeys(), new Storeys(storeys, 420,
                    300))));
        }
        all.add(one(all, 1, "arcade", "no arcade", Map.of()));
        all.add(one(all, 1, "arcade", "an arcade 2.4 m deep", Map.of(kind.arcade(), new Arcade.Walk(240))));
        all.add(one(all, 1, "arcade", "an arcade 3.6 m deep", Map.of(kind.arcade(), new Arcade.Walk(360))));
        all.add(one(all, 1, "arcade", "an arcade, balconies over it", Map.of(kind.arcade(), new Arcade.Walk(300),
                kind.upper(), new Upper.Balconies())));
        all.add(one(all, 1, "arcade", "an arcade, the shops shuttered", Map.of(kind.arcade(), new Arcade.Walk(300),
                kind.front(), new Shopfront.Shuttered())));
        all.add(one(all, 2, "finish", "brick, windows", Map.of(kind.finish(), new Finish.Brick())));
        all.add(one(all, 2, "finish", "brick, balconies", Map.of(kind.finish(), new Finish.Brick(), kind.upper(),
                new Upper.Balconies())));
        all.add(one(all, 2, "finish", "terracotta render", Map.of(kind.finish(), new Finish.Painted(0.78, 0.45,
                0.32), kind.upper(), new Upper.Balconies())));
        all.add(one(all, 2, "finish", "pale blue render", Map.of(kind.finish(), new Finish.Painted(0.62, 0.74,
                0.82))));
        all.add(one(all, 2, "finish", "mint render, no boards", Map.of(kind.finish(), new Finish.Painted(0.66, 0.82,
                0.70), kind.signs(), new Signs.None())));
        all.add(one(all, 3, "size", "three wide shops", Map.of(kind.row(), new Row(3, 600, 1_200))));
        all.add(one(all, 3, "size", "four shops, shallow", Map.of(kind.row(), new Row(4, 450, 900))));
        all.add(one(all, 3, "size", "eight narrow shops", Map.of(kind.row(), new Row(8, 400, 1_200))));
        all.add(one(all, 3, "size", "five shops, deep", Map.of(kind.row(), new Row(5, 500, 1_500))));
        all.add(one(all, 3, "size", "two shops, two storeys", Map.of(kind.row(), new Row(2, 500, 1_000),
                kind.storeys(), new Storeys(2, 400, 300))));
        return all;
    }

    private Matrix.Stood one(final List<Matrix.Stood> before, final int row, final String called, final String said,
                             final Map<Attribute, ValueObject> given) {
        final int column = (int) before.stream().filter(other -> other.row().equals(called)).count();
        return new Matrix.Stood(kind.existence(called + " " + (column + 1), given), called, said, (column - 2)
                * ACROSS, row * ALONG);
    }
}
