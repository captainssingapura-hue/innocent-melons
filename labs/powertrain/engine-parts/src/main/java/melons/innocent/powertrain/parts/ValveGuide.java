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
 * What a valve's stem slides in: a sleeve pressed into the head.
 *
 * @param from  how far up from the valve's seat it begins
 * @param to    how far up it ends
 * @param outer how far round it is outside
 * @param inner how far round it is inside
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record ValveGuide(double from, double to, double outer, double inner, int round, Made made) {

    /** It, called {@code name}, its valve's seat at {@code seat} and its stem going {@code up}. */
    public Part part(final String name, final Vec3 seat, final Vec3 up) {
        final Vec3 middle = seat.plus(up.times((from + to) / 2));
        return new Part(name, Group.ENGINE, false, List.of(new Point("seat", seat)),
                new Sleeve(middle, up, to - from, outer, inner, round).mesh(), made)
                .as(new EngineParts.ValveGuide());
    }
}
