package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The brake for parking, one at each rear wheel: an electric motor and its gears in a case on the caliper's inner
 * cheek, ahead of its bolts, winding a piston out against the pad. Where the wheel is too near for that, the case is
 * nearer the axle, inboard of the pistons. The screw and the wire are not drawn. Every size chosen.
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
    /** How far off the wheel's barrel the case is kept, and how far off the cheek where the pistons are ahead of it. */
    private static final double CLEAR = 0.2;
    private static final double PAST = 1.05;

    /** It. */
    Part part() {
        final Vec3 on = end.caliper();
        final double ahead = end.brake().pistons() + AHEAD + DEEP / 2;
        final double most = most(Math.abs(on.y() - end.middle().y()) + TALL / 2);
        final double cheek = end.disc().x() - end.brake().inner() - (ahead > most ? PAST : GAP);
        final Vec3 middle = new Vec3(cheek, on.y(), end.at(0, 0, Math.min(ahead, most)).z());
        final Vec3 motor = new Vec3(cheek - IN, on.y(), end.at(0, 0, ahead).z() + 0.2);
        final Vec3 half = new Vec3(0, LONG / 2, 0);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("caliper", on);
        return new Making(new Made(Material.PLASTIC, false)).part(NAME, Group.CALIPERS, true, named,
                shapes.joined(List.of(shapes.box(middle.minus(new Vec3(REACH / 2, 0, 0)), REACH, TALL, DEEP),
                        shapes.drum(motor.minus(half), motor.plus(half), MOTOR),
                        shapes.drum(motor.minus(half.times(1.12)), motor.minus(half), MOTOR * 0.6))))
                .as(new AxleParts.ParkingBrakeMotor());
    }

    /** How far ahead of the axle the case's middle may be, its corners {@code up} or down, inside the wheel. */
    private double most(final double up) {
        final double room = end.rim(shapes).inside(end.size()) - CLEAR;
        return Math.sqrt(room * room - up * up) - DEEP / 2;
    }

    /** How it is joined to its {@code caliper}. */
    Connection joined(final Part caliper) {
        return new Connection(NAME, caliper, "carrier", part(), "caliper", Joining.BOLTED);
    }
}
