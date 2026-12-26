package melons.innocent.vehiclelab.forms;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A form being put together from triangles whose turn is known from the drawing it is laid from, not judged by how each
 * comes to lie: so one too thin to judge by does not come out turned over, and what meets in the drawing meets.
 *
 * @param points  its points so far
 * @param facings the way its surface faces at each
 * @param corners its triangles' corners, by those points' numbers
 * @param right   whether what runs round to the left in the drawing does so too seen from outside
 */
record Turned(List<Vec3> points, List<Vec3> facings, List<Integer> corners, boolean right) {

    Turned(final boolean right) {
        this(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), right);
    }

    /** A point at {@code where}, its surface facing {@code facing}: its number. */
    int point(final Vec3 where, final Vec3 facing) {
        points.add(where);
        facings.add(facing.unit());
        return points.size() - 1;
    }

    /** A triangle, {@code left} if it runs round to the left as it is drawn, or as if it were seen from outside. */
    void triangle(final int a, final int b, final int c, final boolean left) {
        corners.addAll(left == right ? List.of(a, b, c) : List.of(a, c, b));
    }

    Mesh formed() {
        return new Mesh(points, facings, corners);
    }
}
