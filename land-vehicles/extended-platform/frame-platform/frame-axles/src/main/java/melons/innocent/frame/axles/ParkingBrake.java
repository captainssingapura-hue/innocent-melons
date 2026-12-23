package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The brake for parking, one at each rear wheel: an electric motor and its gears in a case on the caliper's inner
 * cheek, ahead of its bolts, winding a piston out against the pad. The screw and the wire are not drawn. Every size
 * chosen.
 *
 * @param end    the wheel's end it is on
 * @param shapes what it is shaped with
 */
record ParkingBrake(RearWheel end, Shapes shapes) {

    /** What it is called. */
    static final String NAME = "rear parking brake motor";
    private static final double GAP = 0.03;
    /** The case: how far it is kept ahead of the pistons, and how far in off the cheek it reaches; its size. */
    private static final double AHEAD = 0.35;
    private static final double REACH = 3.9;
    private static final double DEEP = 1.4;
    private static final double TALL = 5;
    /** The motor, upright inboard of it: how round, how long, how far in off the cheek. */
    private static final double MOTOR = 1.9;
    private static final double LONG = 9.6;
    private static final double IN = 5.3;

    /** It. */
    Part part() {
        final Vec3 on = end.caliper();
        final double cheek = end.disc().x() - end.brake().inner() - GAP;
        final Vec3 middle = new Vec3(cheek, on.y(), end.at(0, 0, end.brake().pistons() + AHEAD + DEEP / 2).z());
        final Vec3 motor = middle.minus(new Vec3(IN, 0, -0.2));
        final Vec3 half = new Vec3(0, LONG / 2, 0);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("caliper", on);
        return new Making(new Made(Material.PLASTIC, false)).part(NAME, Group.CALIPERS, true, named,
                shapes.joined(List.of(shapes.box(middle.minus(new Vec3(REACH / 2, 0, 0)), REACH, TALL, DEEP),
                        shapes.drum(motor.minus(half), motor.plus(half), MOTOR),
                        shapes.drum(motor.minus(half.times(1.12)), motor.minus(half), MOTOR * 0.6))))
                .as(new AxleParts.ParkingBrakeMotor());
    }

    /** How it is joined to its {@code caliper}. */
    Connection joined(final Part caliper) {
        return new Connection(NAME, caliper, "carrier", part(), "caliper", Joining.BOLTED);
    }
}
