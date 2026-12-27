package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What presses a diesel's fuel as hard as it is sprayed: a case round a shaft with lobes on it, a head over each lobe
 * whose plunger it drives; and on its end, turned by the same shaft, the small pump that brings the fuel to it from
 * the tank. Its lobes and its plungers are not drawn; its case is hollow round its shaft.
 *
 * @param round  how far round its case is
 * @param length how long that is
 * @param wall   how thick it is
 * @param flange how far past its case the flange it is bolted by goes, and how thick it is
 * @param heads  how far from its flange the middle of each of its heads is
 * @param head   how far round a head is, and how far from its shaft it reaches
 * @param feed   the small pump: how far round it is, and how long
 * @param shaft  how far round its shaft is
 * @param sides  how many flat sides it is round in
 * @param made   what it is made of
 */
public record FuelPump(double round, double length, double wall, Spot flange, List<Double> heads, Spot head, Spot feed,
                       double shaft, int sides, Made made) {
    public FuelPump {
        heads = List.copyOf(heads);
        if (shaft >= round - wall || head.v() <= round) {
            throw new IllegalArgumentException("a shaft of " + shaft + " in a case of " + round);
        }
    }

    /**
     * It, called {@code name}, on what is behind {@code at}, going {@code ahead} from that, its heads {@code up}; its
     * shaft {@code reach} out behind. Its points: its foot; where the gear on its shaft begins, {@code gear} behind;
     * and where each of its heads gives its fuel.
     */
    public Part part(final String name, final Vec3 at, final Vec3 ahead, final Vec3 up, final double gear,
                     final double reach) {
        final Vec3 way = ahead.unit();
        final Shapes shapes = new Shapes(sides);
        final List<Mesh> forms = new ArrayList<>(List.of(cased(at, way),
                shapes.drum(at.minus(way.times(reach)), at.plus(way.times(length)), shaft),
                shapes.drum(at.plus(way.times(length)), at.plus(way.times(length + feed.v())), feed.u())));
        final List<Point> points = new ArrayList<>(List.of(new Point("foot", at),
                new Point("gear", at.minus(way.times(gear)))));
        for (final double along : heads) {
            final Vec3 foot = at.plus(way.times(along));
            forms.add(shapes.drum(foot.plus(up.unit().times(round - wall / 2)), foot.plus(up.unit().times(head.v())),
                    head.u()));
            points.add(new Point("fuel " + (points.size() - 1), foot.plus(up.unit().times(head.v()))));
        }
        return new Part(name, Group.ENGINE, false, points, shapes.joined(forms), made)
                .as(new EngineParts.FuelPump());
    }

    /** Its case and its flange, round its shaft. */
    private Mesh cased(final Vec3 at, final Vec3 way) {
        final double wide = round + flange.u();
        return new Lathed(at, way, List.of(new Spot(0, shaft), new Spot(0, wide), new Spot(flange.v(), wide),
                new Spot(flange.v(), round), new Spot(length, round), new Spot(length, shaft),
                new Spot(length - wall, shaft), new Spot(length - wall, round - wall), new Spot(wall, round - wall),
                new Spot(wall, shaft)), sides).mesh();
    }
}
