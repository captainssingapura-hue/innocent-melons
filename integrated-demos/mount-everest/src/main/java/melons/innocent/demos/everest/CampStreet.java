package melons.innocent.demos.everest;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Sited;
import melons.innocent.shophouses.core.Arcade;
import melons.innocent.shophouses.core.Finish;
import melons.innocent.shophouses.core.Fronts;
import melons.innocent.shophouses.core.Row;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.shophouses.core.Upper;
import melons.innocent.towers.core.Storeys;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A commercial street at Everest's base camp, as such streets are in old towns: the chains of milk tea, coffee, ice
 * cream, fast food and convenience shops found in every one, the snack stalls found in every one, and a few shops
 * for outdoor clothes and gear. Six rows of shop houses, three on each side of a gap 14 m wide, their fronts facing
 * across it, the rows on its south side fronting the other way from those on its north; between two and four storeys,
 * in brick and in renders, some with arcades and some with balconies. The gap runs east and west some 110 m north of
 * the glass tower, where the land falls least, about two metres over all of it. Every row stands at one level, just
 * over the highest the land comes there, each on an earthwork of its own, so their stone walls stand as high over the
 * land as it falls under each, and go down to the solid layer as far as it lies under each. There is no road in the
 * gap yet. The names are written on the boards in plain letters, nothing of any brand's own marks.
 */
public record CampStreet(Relief natural, ShopHouse kind, double across, double along) {

    /** Where the street begins and ends across, and where its middle is along, from the tower's middle, centimetres. */
    private static final double WEST = -8_000;
    private static final double EAST = 50;
    private static final double MIDDLE = 11_000;
    /** How wide the gap is between the rows' fronts, how deep each row, and how far apart two rows stand. */
    private static final double GAP = 1_400;
    private static final double DEEP = 1_200;
    private static final double APART = 500;
    /** How far an earthwork reaches beyond its row, and how far its piers beyond the walls they carry. */
    private static final double APRON = 150;
    private static final double GROWN = 20;
    /** How far apart the land is looked at under the street, to find its level; and to what its level is rounded. */
    private static final double LOOKED = 250;
    private static final double ROUNDED = 10;

    /** The street beside a tower whose middle is at {@code across}, {@code along}, on the land {@code natural}. */
    public CampStreet(final Relief natural, final double across, final double along) {
        this(natural, new ShopHouse(), across, along);
    }

    /** Every row, as each is asked to stand. */
    public List<Sited.Asked> asked() {
        final double level = level();
        final List<Sited.Asked> all = new ArrayList<>();
        double west = WEST;
        west = north(all, level, west, "tea", 6, 450, new Storeys(3, 420, 300), new Arcade.None(), new Upper.Windows(),
                new Finish.Painted(0.78, 0.45, 0.32), List.of(board("MIXUE", 0.84, 0.08, 0.12), board("GUMING",
                        0.18, 0.32, 0.62), board("CHABAIDAO", 0.10, 0.10, 0.12), board("AUNTEA JENNY", 0.90, 0.36,
                        0.52), board("SHUYI", 0.95, 0.78, 0.20), board("YIHETANG", 0.18, 0.55, 0.30)));
        west = north(all, level, west, "coffee", 5, 450, new Storeys(4, 420, 300), new Arcade.Walk(300),
                new Upper.Balconies(), new Finish.Brick(), List.of(board("COCO", 0.92, 0.62, 0.10), board("CHAGEE",
                        0.12, 0.12, 0.14), board("LUCKIN COFFEE", 0.10, 0.24, 0.62), board("COTTI COFFEE", 0.92,
                        0.44, 0.10), board("LUCKY CUP", 0.88, 0.12, 0.16)));
        north(all, level, west, "fast food", 4, 450, new Storeys(2, 420, 300), new Arcade.None(), new Upper.Windows(),
                new Finish.Painted(0.62, 0.74, 0.82), List.of(board("DQ", 0.80, 0.10, 0.14), board("WALLACE", 0.86,
                        0.16, 0.12), board("TASTIEN", 0.95, 0.80, 0.25), board("KFC", 0.76, 0.06, 0.10)));
        west = WEST;
        west = south(all, level, west, "snacks", 6, 500, new Storeys(2, 420, 300), new Arcade.Walk(240),
                new Upper.Windows(), new Finish.Brick(), List.of(board("MCDONALDS", 0.80, 0.08, 0.08),
                        board("ONE METRE SKEWER", 0.20, 0.14, 0.10), board("CHICKEN WING RICE", 0.95, 0.80, 0.25),
                        board("GIANT SQUID", 0.10, 0.30, 0.55), board("CHANGSHA SAUSAGE", 0.72, 0.12, 0.10),
                        board("STINKY TOFU", 0.12, 0.42, 0.25)));
        west = south(all, level, west, "convenience", 5, 450, new Storeys(3, 420, 300), new Arcade.None(),
                new Upper.Balconies(), new Finish.Painted(0.66, 0.82, 0.70), List.of(board("MEIYIJIA", 0.90, 0.20,
                        0.12), board("LAWSON", 0.20, 0.40, 0.75), board("FAMILYMART", 0.10, 0.50, 0.35),
                        board("7-ELEVEN", 0.10, 0.42, 0.28), board("SUMMIT OUTFITTERS", 0.15, 0.15, 0.18)));
        south(all, level, west, "outdoor", 4, 450, new Storeys(4, 420, 300), new Arcade.Walk(300), new Upper.Windows(),
                new Finish.Painted(0.74, 0.74, 0.72), List.of(board("KHUMBU GEAR", 0.90, 0.42, 0.08),
                        board("BASE CAMP EQUIPMENT", 0.12, 0.20, 0.36), board("HIGH PASS APPAREL", 0.30, 0.45, 0.20),
                        board("ICEFALL TREKKING", 0.86, 0.88, 0.90)));
        return all;
    }

    /**
     * The level every row's foot stands at: the highest the land comes under the street's earthworks, rounded up.
     * The land's surface is straight between its points, which are far apart beside a row, so a pad cut under a row
     * lowers none of them and leaves the land standing up through its floor; so the street stands over all of it,
     * the land is cut nowhere, and every earthwork fills, its walls standing as high over the land as it falls.
     */
    public double level() {
        double most = -Double.MAX_VALUE;
        // as far beyond the earthworks as the land's points are apart, so every point its surface is drawn from
        final double beyond = APRON + natural.apart();
        final double reach = GAP / 2 + DEEP + beyond;
        for (double x = WEST - beyond; x <= EAST + beyond; x += LOOKED) {
            for (double z = MIDDLE - reach; z <= MIDDLE + reach; z += LOOKED) {
                most = Math.max(most, natural.natural(across + x, along + z));
            }
        }
        return Math.ceil(most / ROUNDED) * ROUNDED;
    }

    private Signs.Board board(final String name, final double red, final double green, final double blue) {
        return new Signs.Board(name, red, green, blue);
    }

    /** A row on the street's north side, fronting south across the gap, from {@code west}; where the next begins. */
    private double north(final List<Sited.Asked> all, final double level, final double west, final String called,
                         final int bays, final double bay, final Storeys storeys, final Arcade arcade,
                         final Upper upper, final Finish finish, final List<Signs.Board> boards) {
        return row(all, level, west, "north", called, MIDDLE + GAP / 2 + DEEP / 2, new Fronts.TowardLess(),
                new Row(bays, bay, DEEP), Map.of(kind.storeys(), storeys, kind.arcade(), arcade, kind.upper(), upper,
                        kind.finish(), finish, kind.signs(), new Signs.Named(boards)));
    }

    /** A row on the street's south side, fronting north across the gap, from {@code west}; where the next begins. */
    private double south(final List<Sited.Asked> all, final double level, final double west, final String called,
                         final int bays, final double bay, final Storeys storeys, final Arcade arcade,
                         final Upper upper, final Finish finish, final List<Signs.Board> boards) {
        return row(all, level, west, "south", called, MIDDLE - GAP / 2 - DEEP / 2,
                new Fronts.TowardMore(), new Row(bays, bay, DEEP), Map.of(kind.storeys(), storeys, kind.arcade(),
                        arcade, kind.upper(), upper, kind.finish(), finish, kind.signs(), new Signs.Named(boards)));
    }

    private double row(final List<Sited.Asked> all, final double level, final double west, final String side,
                       final String called, final double middle, final Fronts fronts, final Row laid,
                       final Map<Attribute, ValueObject> said) {
        final Map<Attribute, ValueObject> given = new HashMap<>(said);
        given.put(kind.row(), laid);
        given.put(kind.fronts(), fronts);
        final double wide = laid.bays() * laid.bay();
        all.add(new Sited.Asked(kind.existence("the camp street's " + side + " side: " + called, given),
                laid.bays() + " shops on the street's " + side + " side", across + west + wide / 2, along + middle,
                Optional.of(new Filled.Earth(GROWN, APRON)), OptionalDouble.of(level)));
        return west + wide + APART;
    }
}
