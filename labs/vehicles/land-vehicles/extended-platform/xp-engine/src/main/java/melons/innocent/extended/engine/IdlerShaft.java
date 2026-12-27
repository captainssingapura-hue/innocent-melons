package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What an idler gear turns on: a short shaft bolted by its foot to what holds it, the foot holding the gear off that,
 * and at its end a cap that keeps the gear on; oil comes to it through a hole down its middle.
 *
 * @param foot  how far round its foot is
 * @param shaft how far round the gear's bearing on it is
 * @param cap   how far round its cap is, and how thick
 * @param oil   how far round the hole down it is
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record IdlerShaft(double foot, double shaft, Spot cap, double oil, int round, Made made) {

    public IdlerShaft {
        if (oil <= 0 || shaft <= oil || foot <= shaft || cap.u() <= shaft) {
            throw new IllegalArgumentException("a shaft of " + shaft + " between " + foot + " and " + cap.u());
        }
    }

    /**
     * It, called {@code name}, standing {@code way} from {@code at}, its foot {@code off} long and its bearing
     * {@code held}. Its points: its foot, where the gear begins, and {@code points}.
     */
    public Part part(final String name, final Vec3 at, final Vec3 way, final double off, final double held,
                     final List<Point> points) {
        final double end = off + held;
        final List<Point> all = new ArrayList<>(List.of(new Point("foot", at),
                new Point("gear", at.plus(way.unit().times(off)))));
        all.addAll(points);
        return new Part(name, Group.ENGINE, false, all, new Lathed(at, way, List.of(new Spot(0, oil),
                new Spot(0, foot), new Spot(off, foot), new Spot(off, shaft), new Spot(end, shaft),
                new Spot(end, cap.u()), new Spot(end + cap.v(), cap.u()), new Spot(end + cap.v(), oil)), round).mesh(),
                made).as(new EngineParts.IdlerShaft());
    }
}
