package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.Order;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Share;
import com.example.fxsuite.vulkan.view.Plane;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The sheet a cell of a wood is drawn as from far off, and what its bake is asked for by; with no card. */
class WoodSheetTest {

    private static final int SIZE = 128;
    private static final int ACROSS = 50;

    private final TreesFormed formed = new TreesFormed();
    private final Surfaced surfaced = new Surfaced();

    private Relief land(final Heights heights) {
        return new Relief(heights, 200_000, 200_000, 100_000, 2_500);
    }

    private WoodBake bake(final WoodCell cell) {
        return new WoodBake(cell, formed, surfaced, new WoodWorn());
    }

    /** A bake of nothing but heights, as high over the land at each spot as {@code over} says. */
    private Bake raised(final WoodCell cell, final Plane view, final DoubleBinaryOperator over) {
        final int[] relief = new int[SIZE * SIZE];
        for (int point = 0; point < relief.length; point++) {
            final double x = cell.across() + (point % SIZE + 0.5) / SIZE * WoodCell.SIZE;
            final double z = cell.along() + (1 - (point / SIZE + 0.5) / SIZE) * WoodCell.SIZE;
            relief[point] = Share.HEIGHT.packed(view.share(cell.land().high(x, z) + over.applyAsDouble(x, z) - view
                    .middle().y()));
        }
        return new Bake(SIZE, SIZE, List.of(Fact.RELIEF), List.of(relief), 0.5);
    }

    private WoodSheet sheet(final WoodCell cell, final DoubleBinaryOperator over) {
        final WoodBake bake = bake(cell);
        return new WoodSheet(cell, ACROSS, bake.trees(), formed, raised(cell, bake.view(), over), bake.view());
    }

    @Test
    void insideAWoodEachPointIsAsHighOverTheLandAsWhatStandsThereWasBaked() {
        final Relief land = land(new Copse());
        final WoodCell cell = new WoodCell(land, -3, 1);
        // a wood as high as its canopy everywhere, sloping up to the north
        final DoubleBinaryOperator over = (x, z) -> 600 + 0.02 * (z - cell.along());
        final WoodSheet sheet = sheet(cell, over);
        final Mesh mesh = sheet.formed();
        int looked = 0;
        for (int point = 0; point < mesh.points().size(); point++) {
            if (mesh.ons().get(point).z() == 0) {
                final Vec3 at = mesh.points().get(point).plus(sheet.stands());
                final double up = at.y() - land.high(at.x(), at.z());
                // heights are kept in 255 parts of what is looked through, some thirty metres here, the highest quarter
                // of five metres of a slope being had
                assertEquals(over.applyAsDouble(at.x(), at.z()), up, 60, "at " + at);
                assertEquals((at.x() - cell.across()) / WoodCell.SIZE, mesh.ons().get(point).x(), 1e-9);
                assertEquals(1 - (at.z() - cell.along()) / WoodCell.SIZE, mesh.ons().get(point).y(), 1e-9);
                looked++;
            }
        }
        assertEquals((ACROSS + 1) * (ACROSS + 1), looked, "all of a cell full of trees is in it");
    }

    @Test
    void aSheetHasTheWoodAndNeitherTheGladeInItNorTheFieldBesideItAndIsNeverUnderTheLandHoweverCoarse() {
        final Relief land = land(new Copse());
        final Coarser coarser = new Coarser(land);
        // the cell with the glade, and one that the wood's edge would cut were it anywhere but at the cell's
        final WoodCell cell = new WoodCell(land, -1, 0);
        final WoodSheet sheet = sheet(cell, (x, z) -> x > -14_000 && x < -11_000 && z > 11_000 && z < 14_000 ? 0 : 900);
        final Mesh mesh = sheet.formed();
        assertFalse(sheet.empty());
        int lowest = 0;
        for (int triangle = 0; triangle < mesh.triangles(); triangle++) {
            final Vec3 middle = mesh.corner(triangle, 0).plus(mesh.corner(triangle, 1)).plus(mesh.corner(triangle, 2))
                    .times(1.0 / 3).plus(sheet.stands());
            assertFalse(middle.x() > -13_400 && middle.x() < -11_600 && middle.z() > 11_600 && middle.z() < 13_400,
                    "nothing is over the glade: " + middle);
            if (mesh.on(triangle, 0).z() == 0) {
                for (final double step : new double[] {2_500, 5_000}) {
                    assertTrue(middle.y() > coarser.drawn(middle.x(), middle.z(), step), "over the land by points "
                            + step + " apart, at " + middle);
                }
            } else {
                lowest++;
            }
        }
        assertTrue(lowest > 0, "and walls hang from its edges");
        assertTrue(sheet(new WoodCell(land, 1, 1), (x, z) -> 0).empty(), "where no tree is there is no sheet");
        assertEquals(0, new WoodCell(land, 1, 1).trees(0).size());
    }

    @Test
    void whatABakeIsAskedForByIsAnotherForAnotherCellAnotherLandOrAnotherRuleAndTheSameElse() {
        final WoodCell cell = new WoodCell(land(new Copse()), -2, 0);
        final Order order = bake(cell).order(SIZE);
        assertEquals(order, bake(new WoodCell(land(new Copse()), -2, 0)).order(SIZE), "the same land made again");
        assertEquals(order, new WoodBake(cell, new TreesFormed(), new Surfaced(), new WoodWorn()).order(SIZE));
        assertNotEquals(order.described(), bake(new WoodCell(cell.land(), -3, 0)).order(SIZE).described(), "a cell"
                + " beside it");
        assertNotEquals(order.described(), bake(new WoodCell(land(new Copse(8, 0)), -2, 0)).order(SIZE).described(),
                "the same place with its trees grown by another chance");
        assertNotEquals(order.described(), bake(new WoodCell(land(new Copse(7, 1)), -2, 0)).order(SIZE).described(),
                "a place a centimetre higher");
        assertNotEquals(order, bake(cell).order(2 * SIZE), "and in finer pictures");
    }
}
