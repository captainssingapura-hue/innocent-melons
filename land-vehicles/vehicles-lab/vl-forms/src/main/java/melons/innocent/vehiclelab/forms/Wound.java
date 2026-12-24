package melons.innocent.vehiclelab.forms;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A form put together whose triangles go the way round they are given, and are not turned to face out one by one. So a
 * pipe's skin stays one closed body where it is bent so sharply that it folds on the inside of the bend.
 */
final class Wound {

    private final List<Vec3> points = new ArrayList<>();
    private final List<Vec3> facings = new ArrayList<>();
    private final List<Integer> corners = new ArrayList<>();

    /** A point at {@code where}, its surface facing {@code facing} there: its number. */
    int point(final Vec3 where, final Vec3 facing) {
        points.add(where);
        facings.add(facing.unit());
        return points.size() - 1;
    }

    /** A triangle, seen from outside its corners going round to the left. */
    void triangle(final int a, final int b, final int c) {
        corners.addAll(List.of(a, b, c));
    }

    /** What has been put together. */
    Mesh formed() {
        return new Mesh(points, facings, corners);
    }
}
