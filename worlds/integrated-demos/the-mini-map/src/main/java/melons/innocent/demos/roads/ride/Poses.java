package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.PartAt;

import java.util.List;
import java.util.function.Function;

/**
 * A few poses of each machine, unlike each other in everything that moves on it: parts that lie alike in all of them
 * move as one, whatever it does.
 */
record Poses() {

    List<Function<PartAt, Mat4>> car(final CarPlacing placing) {
        final Vec3 here = new Vec3(0, 0, 0);
        return List.of(new CarShown(here, 0, 0, 0, 0, 0, 0, 0, 0), new CarShown(here, 0, 0, 0, 0.03, -0.02, 1.5, 0.2,
                0.7), new CarShown(here, 0, 0, 0, -0.05, 0.04, -2, -0.3, 1.9)).stream().<Function<PartAt, Mat4>>map(
                        it -> part -> placing.moved(part, it)).toList();
    }

    List<Function<PartAt, Mat4>> bike(final Placing placing) {
        final Vec3 here = new Vec3(0, 0, 0);
        return List.of(new Shown(here, 0, 0, 0, 0, 0), new Shown(here, 0, 0, 0.1, 0.2, 40), new Shown(here, 0, 0, -0.2,
                -0.3, 95)).stream().<Function<PartAt, Mat4>>map(it -> part -> placing.moved(part, it)).toList();
    }
}
