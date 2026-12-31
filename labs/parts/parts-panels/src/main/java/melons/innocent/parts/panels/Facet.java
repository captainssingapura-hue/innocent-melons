package melons.innocent.parts.panels;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * A flat face of a mock: its corners in order round it, in centimetres, right, up, and away from whoever is before the
 * panel.
 *
 * @param corners them
 * @param out     which way it faces, one long
 */
public record Facet(List<Vec3> corners, Vec3 out) {

    public Facet {
        corners = List.copyOf(corners);
    }

    /** It joined to {@code forming}. */
    void formed(final Forming forming) {
        final int first = forming.point(corners.getFirst(), out);
        for (int corner = 1; corner < corners.size(); corner++) {
            forming.point(corners.get(corner), out);
            if (corner > 1) {
                forming.faced(first, first + corner - 1, first + corner);
            }
        }
    }
}
