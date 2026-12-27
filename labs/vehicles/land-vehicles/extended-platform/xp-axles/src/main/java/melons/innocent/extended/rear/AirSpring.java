package melons.innocent.extended.rear;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.vehiclelab.forms.Shapes;

/**
 * An air spring: a rounded rubber bellows, bolted at both ends. What fills it, and keeps it level, is not drawn.
 *
 * @param round how round its bellows is
 */
public record AirSpring(double round) implements RearSpring {

    /** How much of its length is air. */
    private static final double AIR = 0.5;

    /** The GLM's. */
    public AirSpring() {
        this(7);
    }

    @Override
    public String called() {
        return "air spring";
    }

    @Override
    public Leaf<?> kind() {
        return new AxleParts.AirSpring();
    }

    @Override
    public Made made() {
        return new Made(Material.RUBBER, true);
    }

    @Override
    public Joining held() {
        return Joining.BOLTED;
    }

    /**
     * Its air shut in: squeezed into less room it pushes harder. Its lower half is taken as the piston it rolls down
     * over, so only the rest is air, an estimate; and what keeps it level by letting air in is left out.
     */
    @Override
    public double pushes(final double standing, final double length, final double shorter) {
        final double air = length * AIR;
        return standing * air / Math.max(1, air - shorter);
    }

    @Override
    public Mesh between(final Vec3 seat, final Vec3 square, final Vec3 top, final Shapes shapes) {
        final Vec3 lift = new Vec3(0, round, 0);
        return shapes.capsule(seat.plus(lift), top.minus(lift), round);
    }
}
