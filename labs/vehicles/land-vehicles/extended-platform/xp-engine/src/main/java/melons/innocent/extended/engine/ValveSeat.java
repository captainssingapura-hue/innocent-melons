package melons.innocent.extended.engine;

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
 * What a valve shuts on: a hard ring let into the cylinder's roof, cut away in a slope the valve's edge lies on.
 *
 * @param valve how far round the valve's head is
 * @param edge  how thick its head is at its edge
 * @param clear how far the ring keeps from it
 * @param slope how far up its slope goes for so far in, the valve shut on it
 * @param wall  how much farther round than the valve it is outside
 * @param high  how high it is
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record ValveSeat(double valve, double edge, double clear, Spot slope, double wall, double high, int round,
                        Made made) {

    /** How far round it is outside. */
    public double outer() {
        return valve + wall;
    }

    /** How far round it is inside, over its slope. */
    public double inner() {
        return valve + clear - slope.v();
    }

    /** It, called {@code name}, its foot's middle at {@code foot}, its valve's stem going {@code up} from there. */
    public Part part(final String name, final Vec3 foot, final Vec3 up) {
        final double low = edge + clear;
        final List<Spot> outline = List.of(new Spot(0, valve + clear), new Spot(0, outer()), new Spot(high, outer()),
                new Spot(high, inner()), new Spot(low + slope.u(), inner()), new Spot(low, valve + clear));
        return new Part(name, Group.ENGINE, false, List.of(new Point("foot", foot)),
                new Lathed(foot, up, outline, round).mesh(), made).as(new EngineParts.ValveSeat());
    }
}
