package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A band that holds a long box to what carries it: over its top, down its far side and back under it, its two ends
 * bolted to what is on its near side.
 *
 * @param round what it goes round, outside
 * @param clear how far from that it is
 * @param thick how thick it is
 * @param wide  how wide
 * @param steps in how many steps it is bent
 * @param made  what it is made of
 */
public record CoolerStrap(Section round, double clear, double thick, double wide, int steps, Made made) {

    private static final double TURN = Math.toRadians(135);

    /**
     * It, called {@code name}, round what has its middle at {@code middle}, its ends {@code near} that by
     * {@code reach}. Its point: where it is bolted, "foot".
     */
    public Part part(final String name, final Vec3 middle, final Vec3 near, final double reach) {
        final double high = round.high() / 2 + clear;
        final List<Spot> outline = new ArrayList<>(bent(clear + thick, false));
        outline.addAll(List.of(new Spot(-reach, high + thick), new Spot(-reach, high)));
        outline.addAll(bent(clear, true));
        outline.addAll(List.of(new Spot(-reach, -high), new Spot(-reach, -high - thick)));
        return new Part(name, Group.EXHAUST, false, List.of(new Point("foot", middle.plus(near.times(reach)))),
                new Plate(outline, List.of(), middle, near.times(-1), new Vec3(0, 1, 0), wide).mesh(), made)
                .as(new AirAndFuel.CoolerStrap());
    }

    /** Round the box {@code out} from it, from under it to over it, or {@code back}. */
    private List<Spot> bent(final double out, final boolean back) {
        final Section grown = new Section(round.wide() + 2 * out, round.high() + 2 * out, round.round());
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double[] on = grown.at((back ? -1 : 1) * TURN * (2.0 * k / steps - 1));
            all.add(new Spot(on[0], on[1]));
        }
        return all;
    }
}
