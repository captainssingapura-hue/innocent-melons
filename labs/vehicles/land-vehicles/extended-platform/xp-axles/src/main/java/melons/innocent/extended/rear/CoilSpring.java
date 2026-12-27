package melons.innocent.extended.rear;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Coil;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.vehiclelab.forms.Shapes;

/**
 * A steel coil spring, standing in the cup on its link and up against its top, held by the load on it. The rubber it
 * sits on is not drawn.
 *
 * @param reach how far from its middle line its wire's middle is
 * @param wire  how round its wire is
 * @param turns how many times round it goes, its ends' closed turns too
 */
public record CoilSpring(double reach, double wire, double turns) implements RearSpring {

    /** How far over its seat's middle the cup's floor is: half the link's sheet, and a little. */
    private static final double FLOOR = 0.45;
    private static final int ROUND = 12;
    /** How stiff spring steel is in twisting, in newtons to the square millimetre. */
    private static final double STEEL = 79_000;

    /** The light pickup's: as wide as goes in the link's cup, of 18 mm wire. */
    public CoilSpring() {
        this(5.25, 0.9, 7.9);
    }

    @Override
    public String called() {
        return "coil spring";
    }

    @Override
    public Leaf<?> kind() {
        return new AxleParts.CoilSpring();
    }

    @Override
    public Made made() {
        return new Made(Material.STEEL, false);
    }

    @Override
    public Joining held() {
        return Joining.SEATED;
    }

    @Override
    public double pushes(final double standing, final double length, final double shorter) {
        return standing + 10 * stiffness() * shorter;
    }

    /** How stiff it is, in newtons to the millimetre: its closed turns, which do not give, left out. */
    public double stiffness() {
        final double thick = 20 * wire;
        final double across = 20 * reach;
        return STEEL * thick * thick * thick * thick / (8 * across * across * across * (turns - 2));
    }

    @Override
    public Mesh between(final Vec3 seat, final Vec3 square, final Vec3 top, final Shapes shapes) {
        return new Coil(seat.plus(square.times(FLOOR)), square, top, new Vec3(0, 1, 0), reach, wire, turns)
                .mesh(new Shapes(ROUND));
    }
}
