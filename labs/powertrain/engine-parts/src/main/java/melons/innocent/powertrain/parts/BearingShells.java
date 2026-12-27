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
 * The two shells a journal or a crankpin turns in, set in the two halves round it, made as one: a thin band.
 *
 * @param wide  how wide they are, along what turns in them
 * @param outer how far round what they are set in is
 * @param inner how far round what turns in them is
 * @param round how many flat sides they are round in
 * @param made  what they are made of
 */
public record BearingShells(double wide, double outer, double inner, int round, Made made) {

    /** They, called {@code name}, their middle at {@code at}, what turns in them lying {@code along}. */
    public Part part(final String name, final Vec3 at, final Vec3 along) {
        return new Part(name, Group.ENGINE, false, List.of(new Point("bearing", at)),
                new Sleeve(at, along, wide, outer, inner, round).mesh(), made).as(new EngineParts.BearingShells());
    }
}
