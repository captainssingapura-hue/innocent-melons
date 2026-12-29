package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * The boughs of a broadleaved tree of no species in particular: as wide and as high as its crown is in full leaf.
 *
 * @param bark their bark
 */
record Broad(Vec3 bark) {

    Crown.Boughs bare() {
        return new Crown.Boughs(350, 1_300, List.of(new Crown.Whorl(5, 340, 370, 760, 18, 2), new Crown.Whorl(4, 520,
                270, 1_060, 15, 2), new Crown.Whorl(3, 760, 140, 1_220, 11, 1)), bark);
    }
}
