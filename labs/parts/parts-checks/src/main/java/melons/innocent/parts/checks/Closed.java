package melons.innocent.parts.checks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Whether a form is closed: every edge of it run along as often one way as the other, so nothing of it is missing and
 * every piece faces out.
 *
 * @param mesh the form
 */
public record Closed(Mesh mesh) {

    /** Refused if it is not. */
    public void checked() {
        final Map<List<Long>, Integer> edges = new HashMap<>();
        for (int t = 0; t < mesh.triangles(); t++) {
            for (int k = 0; k < 3; k++) {
                final Vec3 a = mesh.corner(t, k);
                final Vec3 b = mesh.corner(t, (k + 1) % 3);
                edges.merge(edge(a, b), 1, Integer::sum);
                edges.merge(edge(b, a), -1, Integer::sum);
            }
        }
        assertEquals(0, edges.values().stream().filter(n -> n != 0).count(), "edges with nothing beside them");
    }

    private List<Long> edge(final Vec3 a, final Vec3 b) {
        return List.of(near(a.x()), near(a.y()), near(a.z()), near(b.x()), near(b.y()), near(b.z()));
    }

    private long near(final double at) {
        return Math.round(at * 1e6);
    }
}
