package melons.innocent.extended.rear;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.vehiclelab.forms.Shapes;

/**
 * What a five-link rear axle stands on, each side: a spring from the seat on its link up to its top on the platform.
 * Any kind goes between the same two places.
 */
public interface RearSpring {

    /** What kind it is, as it is called. */
    String called();

    /** That kind, among a vehicle's parts. */
    Leaf<?> kind();

    /** What it is made of, and whether that is bare. */
    Made made();

    /** How each end is held where it stands. */
    Joining held();

    /**
     * How hard it pushes, in newtons.
     *
     * @param standing how hard it pushes as the vehicle stands
     * @param length   how long it is then, in centimetres
     * @param shorter  how much shorter it is now
     */
    double pushes(double standing, double length, double shorter);

    /**
     * It, wherever its seat has got to.
     *
     * @param seat   the middle of its seat
     * @param square the way square off its seat
     * @param top    the middle of its top, which faces straight down
     * @param shapes what it is shaped with
     */
    Mesh between(Vec3 seat, Vec3 square, Vec3 top, Shapes shapes);
}
