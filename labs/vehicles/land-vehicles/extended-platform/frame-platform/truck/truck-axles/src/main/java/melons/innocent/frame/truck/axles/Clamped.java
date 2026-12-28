package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.axles.BumpStop;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What clamps a truck's front spring to its axle, said as the right one: a plate on the spring, two bolts bent to a U
 * over it and down through the axle's pad, their nuts under that; and on the plate a post with the rubber stop that
 * meets the rail.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
public record Clamped(SteerPoints points, Shapes shapes) {

    /** What they are called. */
    static final String NAME = "front spring U-bolts";
    static final String STOP = "front bump stop";
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double GAP = 0.05;
    /** How long the rubber is, and how far round it and the bolt in it are. */
    private static final double RUBBER = 6;
    private static final double STOUT = 4;
    private static final double BOLT = 0.8;
    private static final double NUT = 1.6;
    private static final double END = 0.7;

    /** How far out from the spring's middle the bolts' legs are. */
    double leg() {
        return points.axle().spring().wide() / 2 + wire() + GAP;
    }

    /** How far ahead of the axle and behind it they are. */
    double apart() {
        return points.axle().held().apart();
    }

    double wire() {
        return points.axle().held().wire();
    }

    /** The plate, its bolts and its post. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("pad", points.seat());
        named.put("stop", post());
        final double plate = points.axle().held().plate();
        final double on = points.axle().spring().high() + GAP;
        final double under = -points.axle().beam().pad() - GAP;
        final double crown = on + plate + wire();
        final double high = post().y() - points.seat().y();
        final List<Mesh> made = new ArrayList<>(List.of(
                shapes.box(at(0, on + plate / 2, 0), 2 * (leg() - wire()) - GAP, plate, 2 * (apart() + wire())),
                shapes.box(at(0, (on + plate + high) / 2 - GAP, 0), 7, high - on - plate + 2 * GAP, 9)));
        for (final int along : List.of(1, -1)) {
            final double z = along * apart();
            final double low = under - NUT - END;
            made.add(shapes.pipe(List.of(at(-leg(), low, z), at(-leg(), crown, z), at(leg(), crown, z),
                    at(leg(), low, z)), wire()));
            for (final int side : List.of(1, -1)) {
                made.add(new Shapes(6).drum(at(side * leg(), under - NUT, z), at(side * leg(), under, z),
                        points.axle().held().nut()));
            }
        }
        return new Making(new Made(Material.STEEL, false)).part(NAME, Group.SPRINGS, true, named,
                shapes.joined(made)).as(new AxleParts.SpringClamps());
    }

    /** The rubber on it. */
    Part stop() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("post", post());
        return new Making(new Made(Material.RUBBER, true)).part(STOP, Group.SPRINGS, true, named, rubber(RUBBER))
                .as(new AxleParts.BumpStop());
    }

    /** The rubber with {@code room} left for it. */
    Mesh rubber(final double room) {
        return new BumpStop(RUBBER, STOUT, BOLT).mesh(post().plus(UP.times(GAP)), UP, room);
    }

    /** How much room is left for it, its post at {@code now}. */
    double room(final Vec3 now) {
        return points.frame().ground() - now.y() - GAP;
    }

    /** Where it stands: as far under the rail as leaves the axle its way up. */
    Vec3 post() {
        final Vec3 seat = points.seat();
        return new Vec3(seat.x(), points.frame().ground() - points.axle().free() - RUBBER - GAP, seat.z());
    }

    private Vec3 at(final double x, final double up, final double along) {
        return points.seat().plus(new Vec3(x, up, along));
    }
}
