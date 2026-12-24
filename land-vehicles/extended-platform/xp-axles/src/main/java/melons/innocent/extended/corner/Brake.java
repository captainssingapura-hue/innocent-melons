package melons.innocent.extended.corner;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;

/** A corner's brake: its disc and its caliper, as big as they are and shaped as they are. */
public interface Brake {

    /** How thick its disc is. */
    double thick();

    /** How far in from its disc's middle its shield is. */
    default double shielded() {
        return thick() + 0.6;
    }

    /** How far round its disc is in a wheel whose barrel is {@code inside} from the axle. */
    double round(double inside);

    /** Its disc, {@code round} from its middle at {@code at}. */
    Mesh disc(Vec3 at, double round, Shapes shapes);

    /** Its caliper, astride a disc {@code round} from its middle, fixed to the carrier where {@code points} say. */
    Mesh caliper(WheelEnd points, double round, Shapes shapes);
}
