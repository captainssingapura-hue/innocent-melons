package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Whether forms are closed, as they must be to be weighed ({@link Weighing}) and looked into ({@link Shared}): along
 * every edge as many of a form's triangles go the one way as the other. Points nearer one another than a hundredth of
 * a millimetre are one point.
 */
public record Closing() {

    private static final double NEAR = 1e-3;

    /** Along how many of {@code form}'s edges it is open: none, if it is closed bodies. */
    public long open(final Mesh form) {
        final Map<Vec3, Integer> numbers = numbered(form.points());
        final Map<Long, Integer> edges = new HashMap<>();
        for (int t = 0; t < form.triangles(); t++) {
            for (int k = 0; k < 3; k++) {
                final int from = numbers.get(form.corner(t, k));
                final int to = numbers.get(form.corner(t, (k + 1) % 3));
                final long edge = (long) Math.min(from, to) << Integer.SIZE | Math.max(from, to);
                edges.merge(edge, Integer.compare(to, from), Integer::sum);
            }
        }
        return edges.values().stream().filter(v -> v != 0).count();
    }

    /** Each point's number, the same for points that are one: sorted into cubes, and looked for in those round it. */
    private Map<Vec3, Integer> numbered(final List<Vec3> points) {
        final Map<Vec3, Integer> numbers = new HashMap<>();
        final Map<List<Long>, List<Vec3>> cubes = new HashMap<>();
        for (final Vec3 p : points) {
            if (!numbers.containsKey(p)) {
                final Vec3 same = near(cubes, p);
                numbers.put(p, same == null ? numbers.size() : numbers.get(same));
                if (same == null) {
                    cubes.computeIfAbsent(cube(p, 0, 0, 0), c -> new ArrayList<>()).add(p);
                }
            }
        }
        return numbers;
    }

    /** The point there is already that is one with {@code p}; null if there is none. */
    private Vec3 near(final Map<List<Long>, List<Vec3>> cubes, final Vec3 p) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    for (final Vec3 q : cubes.getOrDefault(cube(p, x, y, z), List.of())) {
                        if (q.minus(p).length() < NEAR) {
                            return q;
                        }
                    }
                }
            }
        }
        return null;
    }

    private List<Long> cube(final Vec3 p, final int x, final int y, final int z) {
        return List.of((long) Math.floor(p.x() / NEAR) + x, (long) Math.floor(p.y() / NEAR) + y,
                (long) Math.floor(p.z() / NEAR) + z);
    }
}
