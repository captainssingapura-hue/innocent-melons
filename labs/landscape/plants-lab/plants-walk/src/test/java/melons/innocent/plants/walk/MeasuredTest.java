package melons.innocent.plants.walk;

import melons.innocent.plants.mocks.Crown;
import melons.innocent.plants.mocks.PlantMock;
import melons.innocent.plants.mocks.PlantSheet;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.tree.Tree;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The low-poly trees of the species that are grown: each as high and as wide as the grown one it is measured from. */
class MeasuredTest {

    private double wide(final Kind kind) {
        return ((Crown.Ringed) ((PlantSheet.Standing) new Measured(kind).sheet()).crown()).rings().stream().mapToDouble(
                Crown.Ring::out).max().orElseThrow();
    }

    @Test
    void eachIsAsHighAndNearlyAsWideAsTheTreeItIsMeasuredFrom() {
        for (final Kind kind : Kind.values()) {
            final Tree tree = kind.tree(1);
            final PlantSheet sheet = new Measured(kind).sheet();
            System.out.printf("%s: %.1f m high, %.1f m out; grown %.1f and %.1f%n", kind.said(), sheet.high() / 100,
                    wide(kind) / 100, tree.height() / 100, tree.reach() / 100);
            assertEquals(tree.height(), sheet.high(), 60, kind.said());
            assertTrue(wide(kind) > 0.5 * tree.reach() && wide(kind) < 1.1 * tree.reach() + 20, kind.said());
            assertTrue(new PlantMock(sheet).near().stream().mapToInt(part -> part.mesh().triangles()).sum() <= 80);
        }
    }

    @Test
    void aPoplarIsAColumnAndARainTreeAnUmbrella() {
        assertTrue(new Measured(Kind.POPLAR).sheet().high() > 4 * wide(Kind.POPLAR));
        assertTrue(new Measured(Kind.RAIN_TREE).sheet().high() < 2 * wide(Kind.RAIN_TREE));
    }
}
