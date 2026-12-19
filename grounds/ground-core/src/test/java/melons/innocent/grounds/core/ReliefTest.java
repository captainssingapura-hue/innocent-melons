package melons.innocent.grounds.core;

import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A square of natural land: a basin in one corner, a plateau over the other, a valley between, stacked in tiles. */
class ReliefTest {

    private final Relief relief = new Relief();
    private final Stack stack = new Stack(relief);
    private final Tile tile = new Tile();
    private final Plan plan = new Plan(tile.all());

    private Existence at(final TileAt where) {
        return tile.existence(where.toString(), Map.of(tile.at(), where));
    }

    private <V extends hue.captains.singapura.tao.ontology.ValueObject> V its(final TileAt where,
            final melons.innocent.core.attributes.Attribute what, final Class<V> as) {
        final Existence one = at(where);
        final Ask ask = new Ask(one.id(), what);
        final Resolved had = new Resolver(plan, wanted -> Map.of(one.id(), one)).resolved(List.of(ask));
        assertEquals(List.of(), had.problems());
        return had.value(ask, as).orElseThrow();
    }

    @Test
    void theBasinIsInOneCornerBelowTheLevelGroundAndIsSmoothAtItsRim() {
        assertEquals(-9_000, relief.high(-160_000, -160_000), 1e-6, "90 m down at its corner");
        assertEquals(0, relief.high(-30_000, -160_000), 1e-6, "level at its rim, 1.3 km out");
        assertTrue(relief.high(-120_000, -160_000) < -1_000 && relief.high(-120_000, -160_000) > -9_000);
        assertEquals(0, relief.high(0, -100_000), 1e-6, "and the ground between is level where height is nothing");
        assertEquals(-1, stack.lowest(), "one layer of tiles under the level ground holds all of it");
    }

    @Test
    void thePlateauIsOverTheOtherCornerAndTheValleyComesDownFromItAndOnIntoTheBasin() {
        assertEquals(40_000, relief.high(160_000, 160_000), 1e-6, "400 m up at its corner");
        assertEquals(40_000, relief.high(160_000, 60_000), 1e-6, "and a kilometre along its edge");
        assertEquals(0, relief.high(160_000, 10_000), 1e-6, "level again beyond the foot of its scarp");
        // down the valley's middle line, from its head 200 m from the corner all the way to the basin's deepest
        double before = 40_000;
        for (double down = 10_000; down <= 450_000; down += 5_000) {
            final double by = down / Math.sqrt(2);
            final double floor = relief.high(160_000 - by, 160_000 - by);
            assertTrue(floor <= before + 1e-6, "never uphill going down it, at " + down);
            assertTrue(before - floor <= 5_000 * 0.35, "nor steeper than a walker takes, at " + down);
            before = floor;
        }
        assertTrue(before < -8_900, "down in the basin's deepest at its end: " + before);
        final double foot = 140_000 / Math.sqrt(2);
        assertEquals(0, relief.high(160_000 - foot, 160_000 - foot), 1e-6, "level with the ground at the scarp's foot");
        final double out = 250_000 / Math.sqrt(2);
        assertTrue(relief.high(160_000 - out, 160_000 - out) < -3_000, "and a channel across the level ground");
        assertEquals(0, relief.high(160_000 - out + 15_000, 160_000 - out - 15_000), 1e-6, "with level ground beside");
        final double mid = 100_000 / Math.sqrt(2);
        assertTrue(relief.high(160_000 - mid, 160_000 - mid) < relief.high(160_000 - mid + 15_000,
                160_000 - mid - 15_000) - 5_000, "and cut well below the scarp beside it");
    }

    @Test
    void itIsStackedInTilesAColumnAsHighAsTheLandThereAndNoHigher() {
        final List<TileAt> tiles = stack.tiles();
        assertEquals(16, stack.across());
        assertEquals(256, tiles.stream().filter(one -> one.layer() == -1).count(), "a tile under all of it");
        assertEquals(List.of(-1, 0, 1), tiles.stream().filter(one -> one.column() == 15 && one.row() == 15)
                .map(TileAt::layer).toList(), "three high under the plateau's corner");
        assertEquals(List.of(-1), tiles.stream().filter(one -> one.column() == 8 && one.row() == 2)
                .map(TileAt::layer).toList(), "one on the level ground");
        assertEquals(List.of(-1), tiles.stream().filter(one -> one.column() == 0 && one.row() == 0)
                .map(TileAt::layer).toList(), "and one in the basin");
        assertTrue(tiles.size() < 400, "few: " + tiles.size());
        assertEquals(new Spot(-160_000, -20_000, -160_000), stack.corner(new TileAt(0, 0, -1)));
    }

    @Test
    void aTileIsFilledToTheSurfaceAndAnySpotOfTheLandIsSaidAlikeByItsTileAndByTheRelief() {
        // under the level ground a tile is full; in the basin it is filled in part; on the scarp two share a column
        assertEquals(List.of(), its(new TileAt(8, 2, -1), tile.pieces(), Pieces.class).all().getFirst().top());
        assertEquals(1, its(new TileAt(0, 0, -1), tile.pieces(), Pieces.class).all().getFirst().top().size());
        final SplittableRandom chance = new SplittableRandom(4);
        final List<TileAt> tried = List.of(new TileAt(0, 0, -1), new TileAt(1, 2, -1), new TileAt(13, 12, 0),
                new TileAt(13, 12, 1), new TileAt(11, 11, 0), new TileAt(15, 9, 0));
        for (final TileAt where : tried) {
            final Pieces said = its(where, tile.pieces(), Pieces.class);
            final Spot corner = stack.corner(where);
            for (int spot = 0; spot < 400; spot++) {
                // at the points of its surface, where the surface is the relief exactly
                final Spot own = new Spot(1_000 * chance.nextInt(20), chance.nextDouble(0, 20_000),
                        1_000 * chance.nextInt(20));
                final boolean ground = corner.up() + own.up() < relief.high(corner.across() + own.across(),
                        corner.along() + own.along());
                assertEquals(ground ? Ground.ROCK : Ground.NOTHING, said.at(own), where + " at " + own);
            }
        }
    }

    private long surfaced(final TileAt where) {
        return its(where, tile.faces(), Faces.class).sheets().stream().flatMap(sheet -> sheet.patches().stream())
                .filter(patch -> patch.corners().getFirst().across() != patch.corners().getLast().across()
                        || patch.corners().getFirst().along() != patch.corners().getLast().along()).count();
    }

    @Test
    void tilesBesideEachOtherMeetAlongTheirEdgeAndEachPatchOfTheLandIsDrawnByOneTile() {
        final Surface one = its(new TileAt(13, 12, 0), tile.surface(), Surface.class);
        final Surface next = its(new TileAt(14, 12, 0), tile.surface(), Surface.class);
        final Surface over = its(new TileAt(13, 12, 1), tile.surface(), Surface.class);
        for (int point = 0; point <= 20; point++) {
            assertEquals(one.point(20, point).up(), next.point(0, point).up(), 1e-9, "the same along the shared edge");
            assertEquals(one.point(point, 7).up(), over.point(point, 7).up() + 20_000, 1e-9, "and through the stack");
        }
        // of the surface: a skirt hangs straight down from each tile's edges besides, its first corner under its last
        final long low = surfaced(new TileAt(13, 12, 0));
        final long high = surfaced(new TileAt(13, 12, 1));
        assertEquals(400, low + high, "the column's 400 patches, each once: " + low + " and " + high);
        // at the map's edge the cut ground is drawn too
        assertTrue(its(new TileAt(15, 15, 1), tile.faces(), Faces.class).sheets().stream().mapToInt(
                sheet -> sheet.patches().size()).sum() >= 40);
    }
}
