package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** One cell: its trees, its slab, and those of its trees that are pines. */
record WinterCell(int column, int row, List<WoodDrawn.Planted> trees, Optional<WinterSlabs.Slabs> slabs, Shaped
        shape,
                    Map<WinterSlabs.Way, Shaped> between, Copied pines) {

    /** How far {@code eye} is from the nearest of it. */
    double away(final Vec3 eye) {
        final Vec3 from = eye.minus(slabs.orElseThrow().corner());
        return new Vec3(from.x() - Math.clamp(from.x(), 0, WinterSlabs.CELL), Math.max(0, from.y() -
                slabs.orElseThrow()
                .top()), from.z() - Math.clamp(from.z(), 0, WinterSlabs.CELL)).length();
    }

    Vec3 middle() {
        return slabs.orElseThrow().corner().plus(new Vec3(WinterSlabs.CELL / 2, 0, WinterSlabs.CELL / 2));
    }

    /** Some trees that stand together, as copies of each grown tree, by its number, about a spot among them. */
    record Copied(Vec3 middle, Map<Integer, Copies> copies) {
    }
}
