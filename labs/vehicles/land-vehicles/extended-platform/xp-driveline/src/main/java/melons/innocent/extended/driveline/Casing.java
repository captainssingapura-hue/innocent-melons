package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A round casing, cast hollow: so far out from its line at each place along it, its wall as thick all along, open at
 * both ends.
 *
 * @param places each place along it, and how far out its outside is there
 * @param wall   how thick its wall is
 */
record Casing(List<Spot> places, double wall) {

    private static final int ROUND = 32;

    /** It, from {@code from} along {@code way}. */
    Mesh mesh(final Vec3 from, final Vec3 way) {
        final List<Spot> outline = new ArrayList<>(places);
        places.reversed().forEach(p -> outline.add(new Spot(p.u(), p.v() - wall)));
        return new Lathed(from, way, outline, ROUND).mesh();
    }
}
