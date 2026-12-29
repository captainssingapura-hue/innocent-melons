package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.Guise;
import melons.innocent.plants.mocks.Look;
import melons.innocent.plants.mocks.PlantMock;
import melons.innocent.grounds.core.Grown;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

/**
 * The sorts of tree as they are formed, once each in every look that is asked for; how far out from its foot one of a
 * sort reaches and how high, at its sort's own size; and what takes a thing that grows from its own frame to where it
 * stands. No card is asked.
 */
final class TreesFormed {

    private final Map<Guise, List<PlantMock.Part>> parts = new ConcurrentHashMap<>();
    private final Map<Growing, Double> wide = new EnumMap<>(Growing.class);

    TreesFormed() {
        Stream.of(Growing.values()).filter(Growing::tree).forEach(sort -> {
            wide.put(sort, most(parts(new Guise(sort, new Look())), point -> Math.hypot(point.x(), point.z())));
        });
    }

    private double most(final List<PlantMock.Part> of, final ToDoubleFunction<Vec3> far) {
        return of.stream().map(PlantMock.Part::mesh).map(Mesh::points).flatMap(List::stream).mapToDouble(far).max()
                .orElseThrow();
    }

    /** What a tree that looks so is made of: its trunk, its crown and whatever lies on that. */
    List<PlantMock.Part> parts(final Guise tree) {
        return parts.computeIfAbsent(tree, one -> new PlantMock(one.sheet()).near());
    }

    /** How far out from its foot {@code tree} reaches. */
    double wide(final Grown tree) {
        return wide.get(tree.sort()) * tree.sized();
    }

    /** How high the top of {@code tree} is, where the land is as high as it is. */
    double top(final Grown tree) {
        return tree.foot().up() + tree.sort().high() * tree.sized();
    }

    /** Where a thing stands: sized, turned about its own upright, stood as it stands, then moved to its foot. */
    Mat4 placed(final Grown one) {
        final Vec3 up = new Vec3(one.up().across(), one.up().up(), one.up().along());
        final Vec3 right = up.cross(new Vec3(0, 0, 1)).unit();
        final Vec3 ahead = right.cross(up);
        final Mat4 stood = new Mat4(new double[] {right.x(), up.x(), ahead.x(), 0, right.y(), up.y(), ahead.y(), 0,
                right.z(), up.z(), ahead.z(), 0, 0, 0, 0, 1});
        return new Mat4(new Vec3(one.foot().across(), one.foot().up() + (one.sort().tree() ? 0 : 3), one.foot()
                .along())).times(stood).times(new Turned(new Vec3(0, 1, 0), one.turned()).matrix()).times(new Sized(
                        one.sized()).matrix());
    }
}
