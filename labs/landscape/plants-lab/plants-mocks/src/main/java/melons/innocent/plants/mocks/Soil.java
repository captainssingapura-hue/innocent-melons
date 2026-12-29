package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.mocks.PlantSheet.Crop;

/**
 * The soil of a patch drawn up along its rows.
 *
 * @param rows how it is planted
 */
record Soil(PlantSheet.Rows rows) {

    Mesh formed() {
        final LowPoly shaping = new LowPoly(new Vec3(0, 0, 0));
        final double wide = rows.apart() * 0.4;
        for (int row = 0; row < rows.many(); row++) {
            final double x = (row + 0.5) * rows.apart() - Crop.ASIDE;
            for (final int side : new int[] {-1, 1}) {
                shaping.lit(new Vec3(side * 0.5, 1, 0).unit(), new Vec3(x + side * wide, 0, -Crop.ASIDE), new Vec3(x
                        + side * wide, 0, Crop.ASIDE), new Vec3(x, rows.ridge(), Crop.ASIDE), new Vec3(x, rows.ridge(),
                                -Crop.ASIDE));
            }
        }
        return shaping.formed();
    }
}
