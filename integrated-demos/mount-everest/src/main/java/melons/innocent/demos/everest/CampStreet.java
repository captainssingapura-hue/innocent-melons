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
import melons.innocent.tenancies.core.FastFood;
import melons.innocent.tenancies.lettings.Letting;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.tenancies.lettings.Throughout;
import melons.innocent.towers.core.Storeys;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * A commercial street at Everest's base camp, as such streets are in old towns: the chains of milk tea, coffee, ice
 * cream, fast food and convenience shops found in every one, the snack stalls found in every one, and a few shops
 * for outdoor clothes and gear. Six rows of shop houses, three on each side of a gap 14 m wide, their fronts facing
 * across it, the rows on its south side fronting the other way from those on its north; between two and four storeys,
 * in brick and in renders, some with arcades. Each row is structure alone; what is in it is let, as the map's set-up
 * says: a shop in each bay of its ground storey and a flat in each over it, but in the fast-food row the standard
 * fast-food restaurant twice, over three bays and two storeys and over two and two; and a few units are not let. The
 * gap runs east and west some 110 m north of the glass tower, where the land falls least, about two metres over all of
 * it. Every row stands at one level, just over the highest the land comes there, each on an earthwork of its own, so
 * their stone walls stand as high over the land as it falls under each, and go down to the solid layer as far as it
 * lies under each. There is no road in the gap yet. The names are written on the boards in plain letters, nothing of
 * any brand's own marks.
 */
public record CampStreet(Relief natural, ShopHouse kind, double across, double along) {

    /** Where the street begins and ends across, and where its middle is along, from the tower's middle, centimetres. */
    private static final double WEST = -8_000;
    private static final double EAST = 1_600;
    private static final double MIDDLE = 11_000;
    /** How wide the gap is between the rows' fronts, how deep each row, how wide a bay, and how far apart two rows. */
    private static final double GAP = 1_400;
    private static final double DEEP = 1_200;
    private static final double BAY = 450;
    private static final double APART = 500;
    /** How far an earthwork reaches beyond its row, and how far its piers beyond the walls they carry. */
    private static final double APRON = 150;
    private static final double GROWN = 20;
    /** How far apart the land is looked at under the street, to find its level; and to what its level is rounded. */
    private static final double LOOKED = 250;
    private static final double ROUNDED = 10;

    /** One row as it is planned: its side and what it is called, its size and looks, and its shops' boards. */
    private record Line(String side, String called, int bays, Storeys storeys, Arcade arcade, Finish finish,
                        boolean balconies, List<Signs.Board> boards) {
    }

    /** The street beside a tower whose middle is at {@code across}, {@code along}, on the land {@code natural}. */
    public CampStreet(final Relief natural, final double across, final double along) {
        this(natural, new ShopHouse(), across, along);
    }

    private List<Line> lines() {
        return List.of(new Line("north", "tea", 6, new Storeys(3, 420, 300), new Arcade.None(), new Finish.Painted(
                        0.78, 0.45, 0.32), false, List.of(board("MIXUE", 0.84, 0.08, 0.12), board("GUMING", 0.18,
                        0.32, 0.62), board("CHABAIDAO", 0.10, 0.10, 0.12), board("AUNTEA JENNY", 0.90, 0.36, 0.52),
                        board("SHUYI", 0.95, 0.78, 0.20), board("YIHETANG", 0.18, 0.55, 0.30))),
                new Line("north", "coffee", 5, new Storeys(4, 420, 300), new Arcade.Walk(300), new Finish.Brick(), true,
                        List.of(board("COCO", 0.92, 0.62, 0.10), board("CHAGEE", 0.12, 0.12, 0.14),
                                board("LUCKIN COFFEE", 0.10, 0.24, 0.62), board("COTTI COFFEE", 0.92, 0.44, 0.10),
                                board("LUCKY CUP", 0.88, 0.12, 0.16))),
                new Line("north", "fast food", 8, new Storeys(3, 420, 300), new Arcade.None(), new Finish.Painted(0.62,
                        0.74, 0.82), false, List.of(board("DQ", 0.80, 0.10, 0.14), board("WALLACE", 0.86, 0.16,
                        0.12), board("TASTIEN", 0.95, 0.80, 0.25))),
                new Line("south", "snacks", 6, new Storeys(2, 420, 300), new Arcade.Walk(240), new Finish.Brick(),
                        false,
                        List.of(board("ONE METRE SKEWER", 0.20, 0.14, 0.10), board("CHICKEN WING RICE", 0.95, 0.80,
                                0.25), board("GIANT SQUID", 0.10, 0.30, 0.55), board("CHANGSHA SAUSAGE", 0.72,
                                0.12, 0.10), board("STINKY TOFU", 0.12, 0.42, 0.25))),
                new Line("south", "convenience", 5, new Storeys(3, 420, 300), new Arcade.None(), new Finish.Painted(
                        0.66, 0.82, 0.70), true, List.of(board("MEIYIJIA", 0.90, 0.20, 0.12), board("LAWSON", 0.20,
                        0.40, 0.75), board("FAMILYMART", 0.10, 0.50, 0.35), board("7-ELEVEN", 0.10, 0.42, 0.28),
                        board("SUMMIT OUTFITTERS", 0.15, 0.15, 0.18))),
                new Line("south", "outdoor", 4, new Storeys(4, 420, 300), new Arcade.Walk(300), new Finish.Painted(
                        0.74, 0.74, 0.72), false, List.of(board("KHUMBU GEAR", 0.90, 0.42, 0.08),
                        board("BASE CAMP EQUIPMENT", 0.12, 0.20, 0.36), board("HIGH PASS APPAREL", 0.30, 0.45,
                                0.20), board("ICEFALL TREKKING", 0.86, 0.88, 0.90))));
    }

    /** What a row is called in the scene. */
    public String name(final String side, final String called) {
        return "the camp street's " + side + " side: " + called;
    }

    /** Every row, as each is asked to stand: structure alone. */
    public List<Sited.Asked> asked() {
        final double level = level();
        final List<Sited.Asked> all = new ArrayList<>();
        double north = WEST;
        double south = WEST;
        for (final Line line : lines()) {
            final boolean mirrored = line.side().equals("south");
            final double west = mirrored ? south : north;
            final Map<Attribute, ValueObject> given = new HashMap<>(Map.of(kind.row(), new Row(line.bays(), BAY,
                    DEEP), kind.storeys(), line.storeys(), kind.arcade(), line.arcade(), kind.finish(),
                    line.finish(), kind.fronts(), mirrored ? new Fronts.TowardMore() : new Fronts.TowardLess()));
            final double wide = line.bays() * BAY;
            final double middle = mirrored ? MIDDLE - GAP / 2 - DEEP / 2 : MIDDLE + GAP / 2 + DEEP / 2;
            all.add(new Sited.Asked(kind.existence(name(line.side(), line.called()), given), line.bays()
                    + " bays on the street's " + line.side() + " side", across + west + wide / 2, along + middle,
                    Optional.of(new Filled.Earth(GROWN, APRON)), OptionalDouble.of(level)));
            if (mirrored) {
                south = west + wide + APART;
            } else {
                north = west + wide + APART;
            }
        }
        return all;
    }

    /**
     * What is let in the rows, as the map's set-up says: in the fast-food row the standard restaurant over its first
     * three bays and two storeys and over the next two, then a shop to each other bay of a ground storey and a flat to
     * each bay over, but for the last snack stall and two flats, which are not let.
     */
    public Lettings lettings() {
        final String food = name("north", "fast food");
        final List<Letting> taken = List.of(new Letting(food, 0, 3, 0, 2, "MCDONALDS at the camp street",
                new FastFood(board("MCDONALDS", 0.80, 0.08, 0.08))), new Letting(food, 3, 2, 0, 2,
                "KFC at the camp street", new FastFood(board("KFC", 0.76, 0.06, 0.10))));
        final Set<String> unlet = Set.of(name("south", "snacks") + ": bay 6 of storey 1", name("south", "outdoor")
                + ": bay 2 of storey 4", name("north", "tea") + ": bay 5 of storey 3");
        final List<Letting> all = new ArrayList<>();
        for (final Line line : lines()) {
            final String name = name(line.side(), line.called());
            new Throughout(name, line.bays(), line.storeys().count(), line.boards(), line.balconies())
                    .around(taken.stream().filter(one -> one.host().equals(name)).toList()).stream()
                    .filter(one -> !unlet.contains(one.address())).forEach(all::add);
        }
        return new Lettings(all);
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
}
