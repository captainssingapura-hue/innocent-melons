package melons.innocent.demos.basemap;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.faces.Cover;
import melons.innocent.furniture.StreetLamp;
import melons.innocent.grounds.core.Facing;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Sited;
import melons.innocent.shophouses.core.Row;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.tenancies.lettings.Letting;
import melons.innocent.tenancies.lettings.Throughout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A street of the town on the base map, as the camp street at Everest is laid out: rows of shop houses on each side
 * of a gap 14 m wide, their fronts facing across it, the south side's rows fronting the other way from the north's;
 * every row at the one level just over the highest the land comes under the street, each on an earthwork of its own
 * that reaches to the middle of the gap under dressed stone, so that the street is paved from row to row. Every unit
 * of every row is let, a shop on the ground and a flat over it; and lamps stand along both sides, a metre and a half
 * out from the fronts and aside from every way in. All in centimetres on the map.
 *
 * @param called  what the street is called
 * @param natural the land as it lies
 * @param kind    the rows' kind of building
 * @param west    where its west end is, across
 * @param middle  where the middle of its gap is, along
 * @param rows    its rows, each side's from the west
 */
record TownStreet(String called, Relief natural, ShopHouse kind, double west, double middle, List<Terrace> rows) {

    /** How wide the gap is between the fronts, how deep a row, how wide a bay, and how far apart two rows. */
    static final double GAP = 1_400;
    static final double DEEP = 1_200;
    static final double BAY = 450;
    static final double APART = 500;
    /** How far an earthwork reaches beyond its row every way, and before its front further, to the gap's middle. */
    static final double PAVED = APART / 2;
    private static final double BEFORE = GAP / 2 - PAVED;
    private static final double GROWN = 20;
    /** How far apart the land is looked at for the street's level, and to what the level is rounded. */
    private static final double LOOKED = 250;
    private static final double ROUNDED = 10;
    /** The lamps: so far out from the fronts, so far apart, and so far aside from the middle of a way in. */
    private static final double KERB = 150;
    private static final double SPACED = 1_650;
    private static final double DOOR = 180;

    TownStreet {
        rows = List.copyOf(rows);
    }

    /** What a row is called in the scene. */
    String name(final Terrace row) {
        return called + "'s " + row.side() + " side: " + row.called();
    }

    /** How far along a side its rows reach from the street's west end, the gaps between them counted. */
    double reach(final String side) {
        final double wide = rows.stream().filter(row -> row.side().equals(side)).mapToDouble(row -> row.bays() * BAY
                + APART).sum();
        return Math.max(0, wide - APART);
    }

    /** Where the street's east end is, across: the longer side's. */
    double east() {
        return west + Math.max(reach("north"), reach("south"));
    }

    /** Every row, as each is asked to stand: structure alone, at the street's level, on its earthwork. */
    List<Sited.Asked> asked() {
        final double level = level();
        final List<Sited.Asked> all = new ArrayList<>();
        double north = west;
        double south = west;
        for (final Terrace row : rows) {
            // the rows on its south side front north, as a row is made, and those on its north side front south
            final boolean southern = row.south();
            final double at = southern ? south : north;
            final Map<Attribute, ValueObject> given = new HashMap<>(Map.of(kind.row(), new Row(row.bays(), BAY,
                    DEEP), kind.storeys(), row.storeys(), kind.arcade(), row.arcade(), kind.finish(), row.finish()));
            final double wide = row.bays() * BAY;
            final double along = southern ? middle - GAP / 2 - DEEP / 2 : middle + GAP / 2 + DEEP / 2;
            all.add(new Sited.Asked(kind.existence(name(row), given), row.bays() + " bays on " + called + "'s "
                    + row.side() + " side", at + wide / 2, along, Optional.of(new Filled.Earth(GROWN, PAVED,
                    new Cover(new Materials.DressedStone()), 0, BEFORE)),
                    OptionalDouble.of(level), southern ? new Facing() : new Facing(0, -1)));
            if (southern) {
                south = at + wide + APART;
            } else {
                north = at + wide + APART;
            }
        }
        return all;
    }

    /** Every unit of every row let: a shop to each bay of the ground storey, its signage as said, a flat over it. */
    List<Letting> lettings() {
        final List<Letting> all = new ArrayList<>();
        for (final Terrace row : rows) {
            all.addAll(new Throughout(name(row), row.bays(), row.storeys().count(), row.shops(), row.balconies())
                    .all());
        }
        return all;
    }

    /**
     * The level every row's foot stands at: the highest the land comes under the street's earthworks and as far
     * beyond them as the land's points are apart, rounded up; so the land is cut nowhere and every earthwork fills.
     */
    double level() {
        double most = -Double.MAX_VALUE;
        final double beyond = PAVED + natural.apart();
        final double reach = GAP / 2 + DEEP + beyond;
        for (double x = west - beyond; x <= east() + beyond; x += LOOKED) {
            for (double z = middle - reach; z <= middle + reach; z += LOOKED) {
                most = Math.max(most, natural.natural(x, z));
            }
        }
        return Math.ceil(most / ROUNDED) * ROUNDED;
    }

    /**
     * Its lamps: along each side, so far out from the fronts, so far apart from a bay in from the west end, the south
     * side's begun half that further east; each put aside from before a way in, and reaching out over the street.
     */
    List<Furniture.Standing> lamps(final StreetLamp lamp) {
        final double level = level();
        final List<Furniture.Standing> all = new ArrayList<>();
        for (final String side : List.of("north", "south")) {
            final boolean north = side.equals("north");
            final double out = north ? middle + GAP / 2 - KERB : middle - GAP / 2 + KERB;
            final List<Double> doors = doors(side);
            int count = 0;
            for (double at = west + BAY + (north ? 0 : SPACED / 2); at < west + reach(side); at += SPACED) {
                double put = at;
                for (final double door : doors) {
                    put = Math.abs(at - door) < DOOR ? at < door ? door - DOOR : door + DOOR : put;
                }
                count++;
                all.add(new Furniture.Standing(lamp.one(called + "'s " + side + " lamp " + count, north ? -1 : 1),
                        "a street lamp on " + called + "'s " + side + " side", put, out, level));
            }
        }
        return all;
    }

    /** Where every way in on the ground stands across on {@code side}: the middle of each bay, each shop a bay. */
    private List<Double> doors(final String side) {
        final List<Double> doors = new ArrayList<>();
        double at = west;
        for (final Terrace row : rows) {
            if (row.side().equals(side)) {
                for (int bay = 0; bay < row.bays(); bay++) {
                    doors.add(at + (bay + 0.5) * BAY);
                }
                at += row.bays() * BAY + APART;
            }
        }
        return doors;
    }
}
