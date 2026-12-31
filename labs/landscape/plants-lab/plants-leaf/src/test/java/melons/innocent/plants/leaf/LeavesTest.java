package melons.innocent.plants.leaf;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Leaves by themselves, with no card. The tree of their kinds has every kind with its meaning; each leaf designed
 * has nothing wrong with its sheet and is of a kind there is; made, it is as long and as wide as its sheet says,
 * alike left and right, has an upper side and an underside that face apart, and is the same leaf made twice; made
 * plainer it has fewer faces and the same size; and its proxy is four faces as long and as wide.
 */
class LeavesTest {

    @Test
    void theKindsOfLeafAreListedEachWithItsMeaning() {
        final var tree = new Foliage().tree();
        assertEquals(8, tree.leaves().size());
        assertEquals(12, tree.nodes().size(), "the leaves, their three parts and the root");
        tree.nodes().forEach(node -> assertTrue(tree.meaning(node).length() > 10, "a meaning for " + node));
    }

    @Test
    void eachLeafIsMadeToItsSheetAlikeLeftAndRightWithTwoSides() {
        for (final LeafDesign design : new Leaves().all()) {
            final LeafSheet sheet = design.sheet();
            assertEquals(List.of(), sheet.problems());
            final Mesh fine = new Blade(design).formed(96);
            final Mesh plain = new Blade(design).formed(24);
            System.out.println(sheet.name() + ": " + fine.triangles() + " faces as made, " + plain.triangles()
                    + " plainer");
            for (final Mesh mesh : List.of(fine, plain, new LeafProxy(sheet).formed())) {
                double left = 0;
                double right = 0;
                double top = 0;
                int upper = 0;
                for (int point = 0; point < mesh.points().size(); point++) {
                    final Vec3 at = mesh.points().get(point);
                    left = Math.min(left, at.x());
                    right = Math.max(right, at.x());
                    top = Math.max(top, at.y());
                    final boolean under = mesh.ons().get(point).z() > 0.5;
                    upper += under ? 0 : 1;
                    assertTrue(mesh.facings().get(point).z() > 0 != under, "the two sides face apart");
                }
                assertEquals(sheet.wide(), right - left, sheet.wide() * 0.04, sheet.name() + " as wide as its sheet");
                assertEquals(-left, right, sheet.wide() * 0.02, "alike left and right");
                assertEquals(sheet.stalk() + sheet.tall(), top, sheet.tall() * 0.02, "as long as its sheet");
                assertEquals(mesh.points().size(), 2 * upper, "an underside to the upper side");
            }
            assertTrue(plain.triangles() < fine.triangles());
            assertEquals(4, new LeafProxy(sheet).formed().triangles());
            assertEquals(fine.points(), new Blade(design).formed(96).points(), "the same leaf made twice");
        }
    }
}
