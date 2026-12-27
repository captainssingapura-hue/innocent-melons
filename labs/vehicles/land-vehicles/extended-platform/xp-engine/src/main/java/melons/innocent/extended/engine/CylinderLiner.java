package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * What a piston runs in, let down into its block: a tube, thicker down to a step on its outside that it stands on.
 *
 * @param bore  how far round it is inside
 * @param wall  how thick it is under its step
 * @param step  how much thicker over it
 * @param seat  how far under its top the step is
 * @param deep  how long it is
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record CylinderLiner(double bore, double wall, double step, double seat, double deep, int round, Made made) {

    public CylinderLiner {
        if (wall <= 0 || step < 0 || seat >= deep) {
            throw new IllegalArgumentException("a liner with a wall, its step over its foot");
        }
    }

    /** How far round it is outside, under its step. */
    public double low() {
        return bore + wall;
    }

    /** The same over it. */
    public double high() {
        return low() + step;
    }

    /** It, called {@code name}, the middle of its top at {@code top}, going {@code down}. */
    public Part part(final String name, final Vec3 top, final Vec3 down) {
        final Mesh form = new Lathed(top, down, List.of(new Spot(0, bore), new Spot(0, high()), new Spot(seat, high()),
                new Spot(seat, low()), new Spot(deep, low()), new Spot(deep, bore)), round).mesh();
        return new Part(name, Group.ENGINE, false, List.of(new Point("seat", top.plus(down.times(seat))),
                new Point("bore", top)), form, made).as(new EngineParts.CylinderLiner());
    }
}
