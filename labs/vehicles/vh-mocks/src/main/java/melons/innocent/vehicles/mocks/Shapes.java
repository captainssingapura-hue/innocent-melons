package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;

/** The shapes of a mock as they are put together, each made of one form or several in the vehicle's own frame. */
final class Shapes {

    private final Forms forms = new Forms();
    private final List<Shape> all = new ArrayList<>();

    /** One of {@code sort} called {@code name}, made of all of {@code meshes}. */
    void put(final Shape.Sort sort, final String name, final Mesh... meshes) {
        put(sort, name, Arrays.asList(meshes));
    }

    void put(final Shape.Sort sort, final String name, final List<Mesh> meshes) {
        final Vec3 middle = new Vec3(middle(meshes, Vec3::x), middle(meshes, Vec3::y), middle(meshes, Vec3::z));
        all.add(new Shape(sort, name, new Merged(meshes.stream().map(mesh -> new Merged.Placed(mesh, new Mat4(middle
                .times(-1)))).toList()).mesh(), middle));
    }

    /** One on each side, each a box from {@code one} to {@code other} on the right; on the left, the same there. */
    void pair(final Shape.Sort sort, final String name, final Vec3 one, final Vec3 other) {
        put(sort, name, forms.box(one, other), forms.box(left(one), left(other)));
    }

    /** One box. */
    void box(final Shape.Sort sort, final String name, final Vec3 one, final Vec3 other) {
        put(sort, name, forms.box(one, other));
    }

    /** One that turns as the vehicle goes, about its own frame's middle, which is at {@code at}. */
    void turning(final Shape.Sort sort, final String name, final Mesh mesh, final Vec3 at, final Shape.Turns turns) {
        all.add(new Shape(sort, name, mesh, at, Optional.of(turns)));
    }

    /** One that spins about its own frame's middle, which is at {@code at}, made of all of {@code meshes}. */
    void spinning(final Shape.Sort sort, final String name, final List<Mesh> meshes, final Vec3 at,
                  final Shape.Spins spins) {
        all.add(new Shape(sort, name, new Merged(meshes.stream().map(mesh -> new Merged.Placed(mesh, new Mat4()))
                .toList()).mesh(), at, Optional.empty(), Optional.of(spins)));
    }

    /** {@code right} on the left. */
    Vec3 left(final Vec3 right) {
        return new Vec3(-right.x(), right.y(), right.z());
    }

    private double middle(final List<Mesh> meshes, final ToDoubleFunction<Vec3> way) {
        final double[] ends = {Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (final Mesh mesh : meshes) {
            for (final Vec3 point : mesh.points()) {
                ends[0] = Math.min(ends[0], way.applyAsDouble(point));
                ends[1] = Math.max(ends[1], way.applyAsDouble(point));
            }
        }
        return (ends[0] + ends[1]) / 2;
    }

    List<Shape> all() {
        return List.copyOf(all);
    }
}
