package melons.innocent.demos.everest;

import hue.captains.singapura.tao.ontology.ValueObject;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.faces.Cover;
import melons.innocent.grounds.core.Facing;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Sited;
import melons.innocent.shophouses.core.Arcade;
import melons.innocent.shophouses.core.Finish;
import melons.innocent.shophouses.core.Row;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.tenancies.core.FastFood;
import melons.innocent.tenancies.core.Shop;
import melons.innocent.tenancies.core.Signage;
import melons.innocent.tenancies.brands.Brand;
import melons.innocent.tenancies.brands.Brands;
import melons.innocent.tenancies.brands.Overrides;
import melons.innocent.tenancies.lettings.Letting;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.tenancies.lettings.Throughout;
import melons.innocent.furniture.StreetLamp;
import melons.innocent.towers.core.Storeys;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.stream.Stream;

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
 * lies under each. There is no road in the gap yet. Each shop trades under one of the invented look-alike brands, its
 * sign as its brand designs it (a lit box, letters standing off a fascia, a projecting disc), unless the map's own file
 * of signs, outside the repository, says otherwise ({@link Overrides}); no real brand's name or mark is in it.
 */
public record CampStreet(Relief natural, ShopHouse kind, double across, double along, Overrides overrides) {

    /** Where the street begins and ends across, and where its middle is along, from the tower's middle, centimetres. */
    private static final double WEST = -8_000;
    private static final double EAST = 1_600;
    private static final double MIDDLE = 11_000;
    /** How wide the gap is between the rows' fronts, how deep each row, how wide a bay, and how far apart two rows. */
    private static final double GAP = 1_400;
    private static final double DEEP = 1_200;
    private static final double BAY = 450;
    private static final double APART = 500;
    /** How far beyond the rows the land is looked at, for the street's level; and how far piers beyond their walls. */
    private static final double APRON = 150;
    /**
     * How far an earthwork reaches beyond its row, set with stone: every way, to halfway to the next row; and before
     * its front, so much further as brings it to the middle of the gap, so that the street is paved from row to row.
     */
    private static final double PAVED = APART / 2;
    private static final double BEFORE = GAP / 2 - PAVED;
    private static final double GROWN = 20;
    /** How far apart the land is looked at under the street, to find its level; and to what its level is rounded. */
    private static final double LOOKED = 250;
    private static final double ROUNDED = 10;
    /**
     * Where the lamps stand: so far out from the rows' fronts, the first a bay in from the street's west end, so far
     * apart along a side, and so far aside from the middle of a way in at the least.
     */
    private static final double KERB = 150;
    private static final double FIRST = BAY;
    private static final double SPACED = 1_650;
    private static final double DOOR = 180;
    /** The addresses of the two restaurants. */
    private static final String MCDANIELS = "McDaniels at the camp street";
    private static final String KFG = "KFG at the camp street";

    /** One row as it is planned: its side and what it is called, its size and looks, and its shops' brands. */
    private record Line(String side, String called, int bays, Storeys storeys, Arcade arcade, Finish finish,
                        boolean balconies, List<Brand> brands) {
    }

    /** The street beside a tower whose middle is at {@code across}, {@code along}, on the land {@code natural}. */
    public CampStreet(final Relief natural, final double across, final double along) {
        this(natural, across, along, new Overrides());
    }

    /** The same, its signs as {@code overrides} say where they say otherwise of any. */
    public CampStreet(final Relief natural, final double across, final double along, final Overrides overrides) {
        this(natural, new ShopHouse(), across, along, overrides);
    }

    private List<Line> lines() {
        final Brands brands = new Brands();
        return List.of(new Line("north", "tea", 6, new Storeys(3, 420, 300), new Arcade.None(), new Finish.Painted(
                        0.78, 0.45, 0.32), false, brands.tea()),
                new Line("north", "coffee", 5, new Storeys(4, 420, 300), new Arcade.Walk(300), new Finish.Brick(), true,
                        brands.coffee()),
                new Line("north", "fast food", 8, new Storeys(3, 420, 300), new Arcade.None(), new Finish.Painted(0.62,
                        0.74, 0.82), false, brands.food()),
                new Line("south", "snacks", 6, new Storeys(2, 420, 300), new Arcade.Walk(240), new Finish.Brick(),
                        false, brands.stalls()),
                new Line("south", "convenience", 5, new Storeys(3, 420, 300), new Arcade.None(), new Finish.Painted(
                        0.66, 0.82, 0.70), true, Stream.concat(brands.convenience().stream(),
                        brands.outdoor().stream().limit(1)).toList()),
                new Line("south", "outdoor", 4, new Storeys(4, 420, 300), new Arcade.Walk(300), new Finish.Painted(
                        0.74, 0.74, 0.72), false, brands.outdoor().subList(1, 5)));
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
            // the rows on its south side front north, as a row is made, and those on its north side front south
            final boolean southern = line.side().equals("south");
            final double west = southern ? south : north;
            final Map<Attribute, ValueObject> given = new HashMap<>(Map.of(kind.row(), new Row(line.bays(), BAY,
                    DEEP), kind.storeys(), line.storeys(), kind.arcade(), line.arcade(), kind.finish(),
                    line.finish()));
            final double wide = line.bays() * BAY;
            final double middle = southern ? MIDDLE - GAP / 2 - DEEP / 2 : MIDDLE + GAP / 2 + DEEP / 2;
            all.add(new Sited.Asked(kind.existence(name(line.side(), line.called()), given), line.bays()
                    + " bays on the street's " + line.side() + " side", across + west + wide / 2, along + middle,
                    Optional.of(new Filled.Earth(GROWN, PAVED, new Cover(new Materials.DressedStone()), 0, BEFORE)),
                    OptionalDouble.of(level), southern ? new Facing() : new Facing(0, -1)));
            if (southern) {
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
        final List<Brand> chains = new Brands().restaurants();
        final List<Letting> taken = List.of(new Letting(food, 0, 3, 0, 2, MCDANIELS, new FastFood(
                overrides.signage(MCDANIELS, chains.get(0)))), new Letting(food, 3, 2, 0, 2, KFG, new FastFood(
                overrides.signage(KFG, chains.get(1)))));
        final Set<String> unlet = Set.of(name("south", "snacks") + ": bay 6 of storey 1", name("south", "outdoor")
                + ": bay 2 of storey 4", name("north", "tea") + ": bay 5 of storey 3");
        final List<Letting> all = new ArrayList<>();
        for (final Line line : lines()) {
            final String name = name(line.side(), line.called());
            final List<Signage> usual = line.brands().stream().map(brand -> brand.design().signage()).toList();
            new Throughout(name, line.bays(), line.storeys().count(), usual, line.balconies())
                    .around(taken.stream().filter(one -> one.host().equals(name)).toList()).stream()
                    .filter(one -> !unlet.contains(one.address())).map(one -> signed(one, line, usual))
                    .forEach(all::add);
        }
        return new Lettings(all);
    }

    /**
     * The street's lamps: along each side, a metre and a half out from the rows' fronts, so far apart from the first a
     * bay in from the street's west end to the last before its side's east end, the south side's begun half that
     * further east than the north's, so that the two are staggered; each put aside from before any shop's way in, to
     * the nearer side of it; each reaching out over the street, its foot at the street's level on its paving.
     */
    public Furniture lamps() {
        final StreetLamp lamp = new StreetLamp();
        final double level = level();
        final List<Furniture.Standing> all = new ArrayList<>();
        for (final String side : List.of("north", "south")) {
            final boolean north = side.equals("north");
            final double out = north ? MIDDLE + GAP / 2 - KERB : MIDDLE - GAP / 2 + KERB;
            final List<Double> doors = doors(side);
            final double east = WEST + lines().stream().filter(line -> line.side().equals(side)).mapToDouble(
                    line -> line.bays() * BAY + APART).sum() - APART;
            int count = 0;
            for (double at = WEST + FIRST + (north ? 0 : SPACED / 2); at < east; at += SPACED) {
                final double put = aside(at, doors);
                count++;
                all.add(new Furniture.Standing(lamp.one("the camp street's " + side + " lamp " + count,
                        north ? -1 : 1), "a street lamp on the " + side + " side", across + put, along + out,
                        level));
            }
        }
        return new Furniture(lamp, all);
    }

    /** {@code at}, or where it is before a way in among {@code doors}, the nearer place beside it clear of it. */
    private double aside(final double at, final List<Double> doors) {
        for (final double door : doors) {
            if (Math.abs(at - door) < DOOR) {
                return at < door ? door - DOOR : door + DOOR;
            }
        }
        return at;
    }

    /**
     * Where every way in on the ground stands across on {@code side}, from the tower's middle: in the middle of each
     * shop on the ground, counted from either end of its row, since a row fronting the other way counts its bays so.
     */
    private List<Double> doors(final String side) {
        final List<Double> doors = new ArrayList<>();
        final List<Letting> let = lettings().all();
        double west = WEST;
        for (final Line line : lines()) {
            if (line.side().equals(side)) {
                final double wide = line.bays() * BAY;
                final String name = name(side, line.called());
                final double start = west;
                let.stream().filter(one -> one.host().equals(name) && one.storey() == 0).forEach(one -> {
                    doors.add(start + (one.bay() + one.bays() / 2.0) * BAY);
                    doors.add(start + wide - (one.bay() + one.bays() / 2.0) * BAY);
                });
                west += wide + APART;
            }
        }
        return doors;
    }

    /** A shop let in {@code line} with its signage as the overrides say, the brand's where they say nothing of it. */
    private Letting signed(final Letting letting, final Line line, final List<Signage> usual) {
        if (!(letting.standard().orElse(null) instanceof Shop shop) || !usual.contains(shop.board())) {
            return letting;
        }
        final Brand brand = line.brands().get(usual.indexOf(shop.board()));
        return new Letting(letting.host(), letting.bay(), letting.bays(), letting.storey(), letting.storeys(),
                letting.address(), new Shop(overrides.signage(letting.address(), brand), shop.shuttered()));
    }

    /**
     * What is wrong with what the overrides say, in words: lines that cannot be read, and lines that name no brand
     * and no address of the street. Nothing, where they say nothing or all of it is right.
     */
    public List<String> unread() {
        final List<String> all = new ArrayList<>(overrides.problems());
        all.addAll(overrides.missed(Set.copyOf(new Brands().all().stream().map(Brand::name).toList()),
                Set.copyOf(lettings().all().stream().map(Letting::address).toList())));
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

}
