package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Mesh;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** A stand-in house's two meshes, with no card. */
class HouseFormedTest {

    @Test
    void aHouseIsWallsWithGablesUnderARoofOfTwoSlopes() {
        final HouseFormed house = new HouseFormed(700, 1_000, 300, 480);
        final Mesh walls = house.walls();
        final Mesh roof = house.roof();
        assertTrue(walls.triangles() == 4 * 2 + 2, "four walls and two gables: " + walls.triangles());
        assertTrue(roof.triangles() == 2 * 2 * 2, "two slopes, a face over and under each: " + roof.triangles());
    }
}
