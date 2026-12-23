package melons.innocent.extended.rear;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.vehiclelab.forms.Shapes;

/**
 * An air spring: a rounded rubber bellows, bolted at both ends. What fills it, and keeps it level, is not drawn.
 *
 * @param round how round its bellows is
 */
public record AirSpring(double round) implements RearSpring {

    /** The GLM's. */
    public AirSpring() {
        this(7);
    }

    @Override
    public String called() {
        return "air spring";
    }

    @Override
    public Made made() {
        return new Made(Material.RUBBER, true);
    }

    @Override
    public Joining held() {
        return Joining.BOLTED;
    }

    @Override
    public Mesh between(final Vec3 seat, final Vec3 square, final Vec3 top, final Shapes shapes) {
        final Vec3 lift = new Vec3(0, round, 0);
        return shapes.capsule(seat.plus(lift), top.minus(lift), round);
    }
}
