package melons.innocent.grounds.walk;

import melons.innocent.grounds.core.Growing;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** The stand-ins for what grows, as meshes, with no card. */
class GrowthFormedTest {

    @Test
    void everySortHasAShapeOfFewTrianglesATreeATrunkAndACrown() {
        for (final Growing sort : Growing.values()) {
            final int triangles = new GrowthFormed().of(sort).stream().mapToInt(part -> part.mesh().triangles()).sum();
            System.out.println(sort + ": " + triangles + " triangles");
            assertTrue(triangles > 0 && triangles <= 220, sort + " is low in triangles: " + triangles);
            assertTrue(new GrowthFormed().of(sort).size() == (sort.tree() ? 2 : 1), sort + "'s parts");
        }
    }
}
