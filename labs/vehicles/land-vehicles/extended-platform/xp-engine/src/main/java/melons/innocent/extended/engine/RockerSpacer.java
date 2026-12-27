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
 * What keeps rockers apart on their shaft: a ring round that, or a sleeve with a lip at either end.
 *
 * @param inner how far round its hole is
 * @param outer how far round it is
 * @param lip   how much farther its ends are, and how long each is; nought for none
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record RockerSpacer(double inner, double outer, Spot lip, int round, Made made) {

    /** It, called {@code name}, from {@code from} to {@code to}. Its point: its middle, "on". */
    public Part part(final String name, final Vec3 from, final Vec3 to) {
        final double length = to.minus(from).length();
        final double wide = outer + lip.u();
        final List<Spot> outline = lip.u() > 0 ? List.of(new Spot(0, inner), new Spot(0, wide), new Spot(lip.v(), wide),
                new Spot(lip.v(), outer), new Spot(length - lip.v(), outer), new Spot(length - lip.v(), wide),
                new Spot(length, wide), new Spot(length, inner))
                : List.of(new Spot(0, inner), new Spot(0, outer), new Spot(length, outer), new Spot(length, inner));
        return new Part(name, Group.ENGINE, false, List.of(new Point("on", from.plus(to).times(0.5))),
                new Lathed(from, to.minus(from), outline, round).mesh(), made).as(new EngineParts.RockerSpacer());
    }
}
