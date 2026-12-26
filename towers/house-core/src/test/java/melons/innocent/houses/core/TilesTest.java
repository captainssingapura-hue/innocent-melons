package melons.innocent.houses.core;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A roof's tiles as they are laid: as many as their columns and courses make; every one over the roof and no further
 * out than the lowest course projects; none passing into another; and from straight above no spot of the roof without
 * a tile over it. Held on the usual house and on others whose roofs, tiles and coursing differ.
 */
@Tag("slow")
class TilesTest {

    private static final int ROUND = 12;
    private static final int UP = 12;

    /** The usual house's roof, and others: steeper and shallower, more and less of each tile showing. */
    private List<Asked> asked() {
        final House house = new House();
        return List.of(new Asked(house, Map.of()), new Asked(house, Map.of(house.roof(), new Gable(38, 80, 60))),
                new Asked(house, Map.of(house.roof(), new Gable(22, 40, 30), house.frame(), new Framed.Concrete())),
                new Asked(house, Map.of(house.coursing(), new Coursing(23, 9, 4))),
                new Asked(house, Map.of(house.tile(), new SmallTile(20, 20, 4.5, 1.2), house.coursing(), new Coursing(
                        28, 6, 6), house.bays(), new Bays(4, 360, 800))));
    }

    @Test
    void asManyTilesAreLaidAsTheirColumnsAndCoursesMake() {
        for (final Asked one : asked()) {
            final Tiled tiled = one.tiles();
            assertEquals(2 * tiled.up().count() * (2 * tiled.pans() + 1) + tiled.along().count(), tiled.count());
            assertEquals(tiled.count(), tiled.laid().size());
            assertEquals(tiled.count(), tiled.laid().stream().distinct().count(), "each in a place of its own");
            assertTrue(tiled.up().exposed() <= one.coursing().exposed(), "no more showing than is asked");
            System.out.println(String.format(Locale.ENGLISH, "TILES %d a slope (%d columns of pans %.2f cm apart, %d"
                    + " courses showing %.2f cm, tilted %.1f degrees), %d along the ridge, %d in all", tiled.slope(),
                    tiled.pans(), tiled.apart(), tiled.up().count(), tiled.up().exposed(), Math.toDegrees(tiled.up()
                    .tilt()), tiled.along().count(), tiled.count()));
        }
    }

    @Test
    void everyTileLiesOverTheRoofAndNoFurtherOutThanTheLowestCourseProjects() {
        for (final Asked one : asked()) {
            final Roofline line = one.line();
            for (final LaidTile tile : one.tiles().laid()) {
                for (final Spot at : spots(tile, 3, 1)) {
                    assertTrue(Math.abs(at.across()) <= line.wide() + 0.01, () -> "between the verges: " + at);
                    assertTrue(tile.on() == 2 || at.minus(tile.bed().foot()).dot(tile.bed().up())
                            >= -one.coursing().projects() - 0.01, () -> "no lower than the lowest course projects: "
                            + at);
                    final double deck = line.ridge() - Math.abs(at.along()) * line.sine() / line.cosine();
                    assertTrue(at.up() >= deck - 0.01, () -> "over the deck: " + at + ", which is at " + deck);
                }
            }
        }
    }

    @Test
    void noTilePassesIntoAnotherItLapsOrLiesBeside() {
        for (final Asked one : asked()) {
            final Tiled tiled = one.tiles();
            double worst = -Double.MAX_VALUE;
            final int course = tiled.up().count() / 2;
            final List<LaidTile> near = new ArrayList<>();
            for (int other = course; other < Math.min(tiled.up().count(), course + 5); other++) {
                for (int column = 3; column < 6; column++) {
                    near.add(tiled.pan(0, column, other));
                    near.add(tiled.cover(0, column, other));
                }
            }
            worst = Math.max(worst, into(near));
            // over the ridge: the uppermost of both slopes and the row along it
            final List<LaidTile> over = new ArrayList<>();
            for (int other = tiled.up().count() - 3; other < tiled.up().count(); other++) {
                for (int column = 0; column < 4; column++) {
                    for (int on = 0; on < 2; on++) {
                        over.add(tiled.pan(on, on == 0 ? column : tiled.pans() - 1 - column, other));
                        over.add(tiled.cover(on, on == 0 ? column : tiled.pans() - column, other));
                    }
                }
            }
            for (int cap = 0; cap < 14; cap++) {
                over.add(tiled.cap(cap));
            }
            final double ridge = into(over);
            System.out.println(String.format(Locale.ENGLISH, "TILES the deepest one goes into another: %.3f cm on a"
                    + " slope, %.3f cm at the ridge", worst, ridge));
            assertTrue(worst < 0.1 && ridge < 0.1, "on a slope " + worst + ", at the ridge " + ridge);
        }
    }

    /** How deep the deepest spot of any of {@code tiles} is in any other: less than nothing, where they are clear. */
    private double into(final List<LaidTile> tiles) {
        double worst = -Double.MAX_VALUE;
        for (final LaidTile one : tiles) {
            final List<Spot> spots = spots(one, ROUND, UP);
            for (final LaidTile other : tiles) {
                if (one != other) {
                    for (final Spot at : spots) {
                        worst = Math.max(worst, other.deep(at));
                    }
                }
            }
        }
        return worst;
    }

    private List<Spot> spots(final LaidTile tile, final int round, final int up) {
        final List<Spot> all = new ArrayList<>();
        final double half = tile.arc().half();
        for (int turn = 0; turn <= round; turn++) {
            for (int step = 0; step <= up; step++) {
                for (final double into : new double[] {0, tile.arc().tile().thick()}) {
                    all.add(tile.at(half * (2.0 * turn / round - 1), tile.length() * step / up, into));
                }
            }
        }
        return all;
    }

    @Test
    void fromStraightAboveNoSpotOfTheRoofIsWithoutATileOverIt() {
        for (final Asked one : asked()) {
            final Roofline line = one.line();
            final int wide = (int) (2 * line.wide());
            final int deep = (int) (2 * line.eave().along());
            final boolean[][] covered = new boolean[wide][deep];
            for (final LaidTile tile : one.tiles().laid()) {
                for (final Spot at : spots(tile, 28, 28)) {
                    final int x = (int) Math.floor(at.across() + line.wide());
                    final int z = (int) Math.floor(at.along() + line.eave().along());
                    if (x >= 0 && z >= 0 && x < wide && z < deep) {
                        covered[x][z] = true;
                    }
                }
            }
            int bare = 0;
            for (int x = 0; x < wide; x++) {
                for (int z = 0; z < deep; z++) {
                    // the last two centimetres at each verge are the curved ends' and the boards'
                    bare += covered[x][z] || x < 2 || x > wide - 3 ? 0 : 1;
                }
            }
            assertEquals(0, bare, "bare square centimetres, of " + wide * deep);
        }
    }

    @Test
    void aTileIsTrulyCurvedAndLiesLessSteeplyThanItsRoof() {
        final LaidTile tile = new Asked(new House(), Map.of()).tiles().pan(0, 5, 5);
        final double half = tile.arc().half();
        final double turned = Math.acos(tile.outward(-half).dot(tile.outward(half)));
        assertEquals(2 * half, turned, 1e-9, "from edge to edge its face turns as far as its arc");
        assertTrue(Math.toDegrees(turned) > 60, "which is " + Math.toDegrees(turned) + " degrees");
        final Spot along = tile.at(0, tile.length(), 0).minus(tile.at(0, 0, 0)).unit();
        final double steep = Math.toDegrees(Math.asin(along.up()));
        assertEquals(28 - Math.toDegrees(tile.tilt()), steep, 1e-6, "its lower end lifted by the tile it laps");
        Stream.of(-half, 0.0, half / 2).forEach(round -> assertEquals(1, tile.outward(round).length(), 1e-9));
    }
}
