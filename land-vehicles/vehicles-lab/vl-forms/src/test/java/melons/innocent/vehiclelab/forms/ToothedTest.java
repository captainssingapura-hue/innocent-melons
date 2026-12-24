package melons.innocent.vehiclelab.forms;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A toothed rim: as much in it as its size says, straight or leaning, few teeth or many; and none cut too deep. */
class ToothedTest {

    private static final Vec3 U = new Vec3(1, 0, 0);
    private static final Vec3 V = new Vec3(0, 1, 0);

    @Test
    void holdsAboutWhatIsUnderItsPitchRound() {
        for (final int teeth : List.of(17, 24, 41, 42, 86, 200)) {
            for (final double lean : List.of(0.0, 0.3, -0.5)) {
                for (final double turned : List.of(0.0, 1.3, 5.9, -2.4)) {
                    final double module = 0.3;
                    final double bore = teeth * module / 4;
                    final Toothed rim = new Toothed(teeth, module, lean, 0.01, bore, 48);
                    final double pitch = rim.pitch();
                    final double whole = Math.PI * (pitch * pitch - bore * bore) * 3;
                    assertEquals(1, held(rim.mesh(new Vec3(2, 5, 1), U, V, -4, -1, turned)) / whole, 0.05,
                            teeth + " teeth leaning " + lean);
                }
            }
        }
    }

    @Test
    void reachesItsTipsAndNoFurther() {
        final Toothed rim = new Toothed(30, 0.25, 0.27, 0.01, 2, 36);
        final Mesh mesh = rim.mesh(new Vec3(0, 0, 0), U, V, 0, 3, 0.4);
        assertEquals(rim.tip(), mesh.points().stream().mapToDouble(p -> Math.hypot(p.x(), p.y())).max().orElseThrow(),
                1e-9);
        assertTrue(rim.root() < rim.pitch() && rim.pitch() < rim.tip());
    }

    @Test
    void refusesTooFewTeethOrABoreIntoThem() {
        assertThrows(IllegalArgumentException.class, () -> new Toothed(9, 0.3, 0, 0, 0.5, 36));
        assertThrows(IllegalArgumentException.class, () -> new Toothed(30, 0.3, 0, 0, 4.4, 36));
    }

    /** How much is in {@code mesh}, its skin facing out. */
    private double held(final Mesh mesh) {
        double all = 0;
        for (int t = 0; t < mesh.triangles(); t++) {
            all += mesh.corner(t, 0).dot(mesh.corner(t, 1).cross(mesh.corner(t, 2))) / 6;
        }
        return all;
    }
}
