package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What one rocker opens two valves by: a bar across their two stems, a foot down at each end on a stem's tip, pushed
 * down in its middle.
 *
 * @param apart how far either side of its middle a stem is
 * @param end   how far round its ends are, seen from over it
 * @param beam  how thick its bar is
 * @param foot  how far round a foot is
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record ValveBridge(double apart, double end, double beam, double foot, int round, Made made) {

    /**
     * It, called {@code name}, the middle of its top at {@code top}, the stems' tips {@code under} that, one stem
     * {@code along} from the other, {@code up} the way they go up. Its points: the farther stem's tip, and its top.
     */
    public Part part(final String name, final Vec3 top, final double under, final Vec3 along, final Vec3 up) {
        return bored(name, top, under, along, up, 0);
    }

    /**
     * The same, but with a hole {@code bore} round through its nearer end instead of a foot under that, for a
     * {@link EngineParts.BridgePin} there; with none if that is nought.
     */
    public Part bored(final String name, final Vec3 top, final double under, final Vec3 along, final Vec3 up,
                      final double bore) {
        final Shapes shapes = new Shapes(round);
        final Outlines outlines = new Outlines(round);
        final List<Spot> spots = new ArrayList<>(outlines.circle(new Spot(apart, 0), end));
        spots.addAll(outlines.circle(new Spot(-apart, 0), end));
        final List<Mesh> forms = new ArrayList<>(List.of(new Plate(new Hull(spots).outline(),
                bore > 0 ? List.of(outlines.circle(new Spot(-apart, 0), bore)) : List.of(),
                top.minus(up.times(beam / 2)), along, up.cross(along), beam).mesh()));
        for (final int side : bore > 0 ? List.of(1) : List.of(1, -1)) {
            final Vec3 on = top.plus(along.times(side * apart));
            forms.add(shapes.drum(on.minus(up.times(under)), on.minus(up.times(beam)), foot));
        }
        return new Part(name, Group.ENGINE, false, List.of(new Point("tip",
                top.plus(along.times(apart)).minus(up.times(under))), new Point("top", top)), shapes.joined(forms),
                made).as(new EngineParts.ValveBridge());
    }
}
