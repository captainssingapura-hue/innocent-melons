package melons.innocent.powertrain.parts;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.powertrain.existences.EngineParts;

import java.util.List;

/**
 * What holds a head down on its block: a long bolt, six sided at its top.
 *
 * @param head  how far round its head is, to a corner
 * @param high  how high its head is
 * @param shank how far round the rest of it is
 * @param under how long that is
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record HeadBolt(double head, double high, double shank, double under, int round, Made made) {

    private static final int SIDES = 6;

    /** It, called {@code name}, its head down on {@code on}, {@code up} up. */
    public Part part(final String name, final Vec3 on, final Vec3 up) {
        return new Part(name, Group.ENGINE, false, List.of(new Point("head", on)), new Shapes(round).joined(List.of(
                new Shapes(SIDES).drum(on, on.plus(up.times(high)), head),
                new Shapes(round).drum(on.minus(up.times(under)), on, shank))), made).as(new EngineParts.HeadBolt());
    }
}
