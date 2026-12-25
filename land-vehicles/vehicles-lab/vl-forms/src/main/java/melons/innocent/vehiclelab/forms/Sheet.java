package melons.innocent.vehiclelab.forms;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A thin sheet bent any way, as a blade of a fan is: the surface in its middle given as rows of places, as many in each
 * row, and it as thick all over, half on either side of that.
 *
 * @param rows  its middle surface, row by row
 * @param thick how thick it is
 */
public record Sheet(List<List<Vec3>> rows, double thick) {

    public Sheet {
        rows = rows.stream().map(List::copyOf).toList();
        final int wide = rows.getFirst().size();
        if (rows.size() < 2 || wide < 2 || rows.stream().anyMatch(r -> r.size() != wide)) {
            throw new IllegalArgumentException("a sheet of rows of as many places each");
        }
    }

    /** It. */
    public Mesh mesh() {
        final Forming forming = new Forming(rows.getFirst().getFirst());
        final int last = rows.size() - 1;
        final int wide = rows.getFirst().size() - 1;
        for (int i = 0; i < last; i++) {
            for (int j = 0; j < wide; j++) {
                for (final int side : List.of(1, -1)) {
                    final int s = side;
                    faced(forming, corners(i, j).stream().map(c -> forming.point(at(c, s), way(c).times(s))).toList());
                }
            }
        }
        for (int j = 0; j < wide; j++) {
            edge(forming, new int[]{0, j}, new int[]{0, j + 1}, at(0, j).minus(at(1, j)));
            edge(forming, new int[]{last, j}, new int[]{last, j + 1}, at(last, j).minus(at(last - 1, j)));
        }
        for (int i = 0; i < last; i++) {
            edge(forming, new int[]{i, 0}, new int[]{i + 1, 0}, at(i, 0).minus(at(i, 1)));
            edge(forming, new int[]{i, wide}, new int[]{i + 1, wide}, at(i, wide).minus(at(i, wide - 1)));
        }
        return forming.formed();
    }

    private List<int[]> corners(final int i, final int j) {
        return List.of(new int[]{i, j}, new int[]{i + 1, j}, new int[]{i + 1, j + 1}, new int[]{i, j + 1});
    }

    /** Its edge from {@code a} to {@code b}, facing {@code out}. */
    private void edge(final Forming forming, final int[] a, final int[] b, final Vec3 out) {
        final List<Integer> points = new ArrayList<>();
        points.add(forming.point(at(a, 1), out));
        points.add(forming.point(at(b, 1), out));
        points.add(forming.point(at(b, -1), out));
        points.add(forming.point(at(a, -1), out));
        faced(forming, points);
    }

    private void faced(final Forming forming, final List<Integer> of) {
        forming.faced(of.get(0), of.get(1), of.get(2));
        forming.faced(of.get(0), of.get(2), of.get(3));
    }

    private Vec3 at(final int i, final int j) {
        return rows.get(i).get(j);
    }

    /** Where its skin is over place {@code c} of its middle, on the one side or the other. */
    private Vec3 at(final int[] c, final int side) {
        return at(c[0], c[1]).plus(way(c).times(side * thick / 2));
    }

    /** Square to it at {@code c}. */
    private Vec3 way(final int[] c) {
        final int last = rows.size() - 1;
        final int wide = rows.getFirst().size() - 1;
        final Vec3 down = at(Math.min(c[0] + 1, last), c[1]).minus(at(Math.max(c[0] - 1, 0), c[1]));
        final Vec3 over = at(c[0], Math.min(c[1] + 1, wide)).minus(at(c[0], Math.max(c[1] - 1, 0)));
        return down.cross(over).unit();
    }
}
