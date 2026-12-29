package melons.innocent.building.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Clip;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A house's two meshes and its solid, with no card. */
class HouseMockTest {

    @Test
    void aHouseIsWallsWithGablesUnderARoofOfTwoSlopes() {
        final HouseMock house = new HouseMock(Housing.COTTAGE.sheet());
        final Mesh walls = house.walls();
        final Mesh roof = house.roof();
        assertTrue(walls.triangles() == 4 * 2 + 2, "four walls and two gables: " + walls.triangles());
        assertTrue(roof.triangles() == 2 * 2 * 2, "two slopes, a face over and under each: " + roof.triangles());
    }

    @Test
    void howeverAHouseIsTurnedAllOfItIsWithinItsBox() {
        final HouseMock house = new HouseMock(Housing.COTTAGE.sheet());
        final Spot foot = new Spot(5_000, 200, -3_000);
        final Bounds box = house.within(foot, 1.3);
        for (int turned = 0; turned < 360; turned += 15) {
            final Mat4 placed = new Mat4(new Vec3(foot.across(), foot.up(), foot.along())).times(new Turned(new Vec3(0,
                    1, 0), turned).matrix()).times(new Sized(1.3).matrix());
            for (final Mesh mesh : List.of(house.walls(), house.roof())) {
                for (final Vec3 point : mesh.points()) {
                    final Clip at = placed.clip(point);
                    assertTrue(box.overlaps(new Bounds(new Spot(at.x(), at.y(), at.z()), 1e-6)), turned
                            + " degrees round, " + point + " is out of " + box);
                }
            }
        }
    }

    @Test
    void whatIsRunIntoIsAsBigAsItsWallsAndItsRidge() {
        for (final Housing one : Housing.values()) {
            final Bounds box = new HouseMock(one.sheet()).solid().bounds();
            assertEquals(one.sheet().wide(), box.most().across() - box.least().across(), 1e-9, one.title());
            assertEquals(one.sheet().deep(), box.most().along() - box.least().along(), 1e-9, one.title());
            assertEquals(one.sheet().ridge(), box.most().up(), 1e-9, one.title());
        }
    }
}
