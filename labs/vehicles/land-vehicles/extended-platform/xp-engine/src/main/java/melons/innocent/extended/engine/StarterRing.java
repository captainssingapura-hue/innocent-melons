package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Toothed;

import java.util.List;

/**
 * The toothed ring shrunk on a flywheel's edge, that the starter's small gear turns the engine over by.
 *
 * @param teeth  how many teeth it has
 * @param module how far across it is for each of them
 * @param wide   how wide it is
 * @param slack  how much thinner each tooth is than its share
 * @param made   what it is made of
 */
public record StarterRing(int teeth, double module, double wide, double slack, Made made) {

    /** How far round it is over its teeth. */
    public double reach() {
        return toothed(module, 3).tip();
    }

    /** It, called {@code name}, round what is {@code inside} round, its front {@code front} along the engine. */
    Part part(final String name, final double inside, final double front, final int round) {
        return new GearWheel(List.of(new GearWheel.Row(toothed(inside, round), front - wide, front, 0)), List.of(),
                round, made).part(name, new Spot(0, 0), List.of(new Point("front", new Vec3(0, 0, front))),
                new EngineParts.StarterRing());
    }

    private Toothed toothed(final double inside, final int round) {
        return new Toothed(teeth, module, 0, slack, inside, round);
    }
}
