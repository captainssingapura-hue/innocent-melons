package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.spec.LiveMounts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.BallJoint;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What steers a live front axle: the steering gear, a box inside the left rail with its shaft down out of it; the arm
 * on that; the drag link from the arm's end across to the right; and the tie rod it pushes, from one wheel's carrier to
 * the other's. The gear's column and pipes are not drawn.
 *
 * @param points the axle's points
 * @param shapes what they are shaped with
 */
record LiveFrontSteering(LiveFrontPoints points, Shapes shapes) {

    private static final Making STEEL = new Making(new Made(Material.STEEL, true));
    private static final Making CAST = new Making(new Made(Material.IRON, false));
    private static final Vec3 UP = new Vec3(0, 1, 0);
    /** The gear, in centimetres: its piston's bore, how long that is, and its shaft's housing. */
    private static final double BORE = 5;
    private static final double LONG = 22;
    private static final double NECK = 3.2;
    private static final double SHAFT = 1.8;
    /** How far under its middle its housing ends and how far under that its arm is. */
    private static final double DOWN = 11;
    private static final double ARM = 1.6;
    /** How far off the rail's side it is. */
    private static final double GAP = 0.05;
    /** How far a ball's pin reaches up into the arm. */
    private static final double PIN = 6;

    /** The steering gear. */
    Part gear() {
        final double along = points.mounts().gear();
        final double rail = -points.frame().across().at(along).near();
        final double up = points.frame().upright().at(along).middle();
        final Vec3 left = new Vec3(rail, up, along);
        final Vec3 piston = new Vec3(least() + GAP + BORE + 1, up, along);
        final Vec3 shaft = new Vec3(shaft().x(), up, shaft().z());
        final Vec3 half = new Vec3(0, 0, LONG / 2);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("rail, left", left);
        named.put("rail, right", points.mirrored(left));
        named.put("shaft", shaft());
        return CAST.part(LiveMounts.GEAR, Group.STEERING, false, named, shapes.joined(List.of(
                shapes.drum(piston.minus(half), piston.plus(half), BORE),
                shapes.box(new Vec3(least() + GAP + 1.5, up, along), 3, 10, LONG - 4),
                shapes.box(new Vec3(shaft.x(), up, (piston.z() + shaft.z()) / 2), 2 * NECK, 6, shaft.z() - piston.z()),
                shapes.drum(shaft.minus(UP.times(DOWN)), shaft.plus(UP.times(4)), NECK),
                shapes.drum(shaft(), shaft.minus(UP.times(DOWN - 0.2)), SHAFT),
                shapes.drum(piston.minus(half).plus(UP.times(1)), piston.minus(half).plus(new Vec3(0, 1, -2.5)), 1.2))))
                .as(new AxleParts.SteeringGear());
    }

    /** How far in the rail's inner side comes beside it, on the left. */
    private double least() {
        final double along = points.mounts().gear();
        return -Math.min(points.frame().across().at(along + LONG / 2).near(),
                points.frame().across().at(along - LONG / 2).near());
    }

    /** Where the arm is on the gear's shaft. */
    Vec3 shaft() {
        final Vec3 end = points.pitman();
        return new Vec3(end.x(), points.frame().upright().at(points.mounts().gear()).middle() - DOWN - ARM - 1,
                end.z() + points.axle().linkage().arm());
    }

    /** The arm on it. */
    Part arm() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final Vec3 end = points.pitman();
        final Vec3 from = shaft();
        final Vec3 pin = end.plus(UP.times(PIN - 1.5));
        named.put("shaft", from);
        named.put("ball", end);
        return STEEL.part("pitman arm", Group.STEERING, false, named, shapes.joined(List.of(
                shapes.drum(from.minus(UP.times(ARM)), from.plus(UP.times(ARM - 0.2)), 2.8),
                shapes.capsule(from.minus(UP.times(0.3)), pin, 1.3), shapes.drum(pin.minus(UP), pin.plus(UP), 1.9))))
                .as(new AxleParts.PitmanArm());
    }

    /** The drag link. */
    Part drag() {
        final Vec3 from = points.pitman();
        final Vec3 to = points.drag();
        final Linkage by = points.axle().linkage();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("arm", from);
        named.put("tie rod", to);
        return STEEL.part("drag link", Group.STEERING, false, named, shapes.joined(List.of(
                shapes.drum(from, to, by.round()),
                new BallJoint(from, UP, by.ball(), PIN, shapes.round()).mesh(),
                new BallJoint(to, UP.times(-1), by.ball(), by.dragOver(), shapes.round()).mesh())))
                .as(new AxleParts.DragLink());
    }

    /** The tie rod. */
    Part tie() {
        final Vec3 right = points.tie();
        final Vec3 left = points.mirrored(right);
        final Linkage by = points.axle().linkage();
        final double pin = points.pinned() + 2.2;
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("end, right", right);
        named.put("end, left", left);
        named.put("drag link", points.drag());
        return STEEL.part("front tie rod", Group.STEERING, false, named, shapes.joined(List.of(
                shapes.drum(left, right, by.round()),
                new BallJoint(right, UP, by.ball(), pin, shapes.round()).mesh(),
                new BallJoint(left, UP, by.ball(), pin, shapes.round()).mesh()))).as(new AxleParts.TieRod());
    }
}
