package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

/**
 * The sorts of tree as they are formed, once each; how far out from its foot one of a sort reaches and how high, at its
 * sort's own size; and what takes a thing that grows from its own frame to where it stands. No card is asked.
 */
final class TreesFormed {

    private final Map<Growing, List<GrowthFormed.Part>> parts = new EnumMap<>(Growing.class);
    private final Map<Growing, Double> wide = new EnumMap<>(Growing.class);
    private final Map<Growing, Double> tall = new EnumMap<>(Growing.class);

    TreesFormed() {
        Stream.of(Growing.values()).filter(Growing::tree).forEach(sort -> {
            final List<GrowthFormed.Part> formed = new GrowthFormed().of(sort);
            parts.put(sort, formed);
            wide.put(sort, most(formed, point -> Math.hypot(point.x(), point.z())));
            tall.put(sort, most(formed, Vec3::y));
        });
    }

    private double most(final List<GrowthFormed.Part> of, final ToDoubleFunction<Vec3> far) {
        return of.stream().map(GrowthFormed.Part::mesh).map(Mesh::points).flatMap(List::stream).mapToDouble(far).max()
                .orElseThrow();
    }

    List<GrowthFormed.Part> parts(final Growing sort) {
        return parts.get(sort);
    }

    /** How far out from its foot {@code tree} reaches. */
    double wide(final Grown tree) {
        return wide.get(tree.sort()) * tree.sized();
    }

    /** How high the top of {@code tree} is, where the land is as high as it is. */
    double top(final Grown tree) {
        return tree.foot().up() + tall.get(tree.sort()) * tree.sized();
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
