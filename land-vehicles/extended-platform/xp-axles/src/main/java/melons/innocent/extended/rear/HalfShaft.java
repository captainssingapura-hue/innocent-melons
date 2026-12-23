package melons.innocent.extended.rear;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.List;

/**
 * A half shaft, from the differential's side to the hub: a joint at each end that turns whichever way the shaft leans,
 * each in its housing with a boot over its mouth, the bar between them, and the stub on splines through the carrier
 * into the hub. The inner joint lets it grow longer and shorter as the wheel goes up and down.
 *
 * @param side   where it goes into the differential
 * @param shapes what it is shaped with
 */
public record HalfShaft(Vec3 side, Shapes shapes) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    /** How round each joint's housing is, how long the inner is and the outer; how far in from the hub it begins. */
    private static final double HOUSING = 4.5;
    private static final double INNER = 6.5;
    private static final double OUTER = 5;
    private static final double STUB = 5.3;
    private static final double SPLINES = 1.8;
    private static final double BAR = 1.6;
    /** The boots, in three folds narrowing to the bar: how round the first is and how long each. */
    private static final double BOOT = 3.7;
    private static final double FOLD = 1.6;

    /**
     * It, going into the hub at {@code hub}, whose axle points {@code out}: as it stands, or with the wheel anywhere
     * else.
     */
    public Mesh to(final Vec3 hub, final Vec3 out) {
        final Vec3 mouth = hub.minus(out.times(STUB + OUTER));
        final Vec3 inside = side.plus(ACROSS.times(INNER));
        final Vec3 from = inside.minus(ACROSS.times(INNER / 2));
        final Vec3 to = mouth.plus(out.times(OUTER / 2));
        final Vec3 way = to.minus(from).unit();
        return shapes.joined(List.of(shapes.drum(side, inside, HOUSING),
                fold(inside, way, 0), fold(inside, way, 1), fold(inside, way, 2),
                shapes.drum(from, to, BAR),
                fold(mouth, way.times(-1), 0), fold(mouth, way.times(-1), 1), fold(mouth, way.times(-1), 2),
                shapes.drum(mouth, hub.minus(out.times(STUB)), HOUSING),
                shapes.drum(hub.minus(out.times(STUB)), hub, SPLINES)));
    }

    /** From the middle of its inner joint to the middle of its outer one: as that changes, the inner one slides. */
    public double length(final Vec3 hub, final Vec3 out) {
        return between(hub, out).length();
    }

    /** How far it bends at each joint, in degrees, the inner one first. */
    public double[] bent(final Vec3 hub, final Vec3 out) {
        final Vec3 way = between(hub, out).unit();
        return new double[] {Math.toDegrees(Math.acos(Math.min(1, way.dot(ACROSS)))),
                Math.toDegrees(Math.acos(Math.min(1, way.dot(out))))};
    }

    private Vec3 between(final Vec3 hub, final Vec3 out) {
        return hub.minus(out.times(STUB + OUTER / 2)).minus(side.plus(ACROSS.times(INNER / 2)));
    }

    /** A boot's fold {@code k} on from {@code mouth} along {@code way}. */
    private Mesh fold(final Vec3 mouth, final Vec3 way, final int k) {
        return shapes.drum(mouth.plus(way.times((k - 0.1) * FOLD)), mouth.plus(way.times((k + 1) * FOLD)),
                BOOT - k * 0.6);
    }
}
