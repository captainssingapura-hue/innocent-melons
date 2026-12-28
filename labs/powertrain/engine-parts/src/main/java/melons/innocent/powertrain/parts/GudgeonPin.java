package melons.innocent.powertrain.parts;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.powertrain.existences.EngineParts;

import java.util.List;

/**
 * The pin a rod's small end swings on in its piston: a tube.
 *
 * @param length how long it is
 * @param outer  how far round it is
 * @param inner  how far round its hole
 * @param round  how many flat sides it is round in
 * @param made   what it is made of
 */
public record GudgeonPin(double length, double outer, double inner, int round, Made made) {

    /** It, called {@code name}, its middle at {@code at}, lying {@code along}. */
    public Part part(final String name, final Vec3 at, final Vec3 along) {
        return new Part(name, Group.ENGINE, false, List.of(new Point("middle", at)),
                new Sleeve(at, along, length, outer, inner, round).mesh(), made).as(new EngineParts.GudgeonPin());
    }
}
