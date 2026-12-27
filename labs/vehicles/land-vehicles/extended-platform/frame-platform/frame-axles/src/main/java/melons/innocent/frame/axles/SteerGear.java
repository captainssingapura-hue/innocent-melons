package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.spec.SteerMounts;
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
 * What steers a truck's front axle: the steering gear, bolted to the left rail's outer side, its piston upright and its
 * shaft across; the arm on that; the drag link back to the left carrier's arm; and the tie rod from the one carrier to
 * the other. The gear's column and pipes are not drawn.
 *
 * @param points the axle's points
 * @param shapes what they are shaped with
 */
record SteerGear(SteerPoints points, Shapes shapes) {

    /** What they are called. */
    static final String PITMAN = "pitman arm";
    static final String DRAG = "drag link";
    static final String TIE = "front tie rod";
    private static final Making STEEL = new Making(new Made(Material.STEEL, true));
    private static final Making CAST = new Making(new Made(Material.IRON, false));
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 IN = new Vec3(1, 0, 0);
    /** The gear, in centimetres: its piston's bore, how long that is, how far behind its shaft; its shaft's housing. */
    private static final double BORE = 4.8;
    private static final double LONG = 25;
    private static final double BEHIND = 8.5;
    private static final double NECK = 4.4;
    private static final double SHAFT = 2;
    /** How thick its foot on the rail is, and how far off that it is. */
    private static final double FOOT = 2.5;
    private static final double GAP = 0.05;
    /** The arm: how thick, how far round its hub and its end, and how far out of the ball's middle it is. */
    private static final double ARM = 2.8;
    private static final double HUB = 3.6;
    private static final double END = 2.4;
    private static final double OUT = 4;

    /** The steering gear. */
    Part gear() {
        final Vec3 shaft = points.shaft();
        final double rail = -points.frame().across().at(shaft.z()).far();
        final Vec3 left = new Vec3(rail, shaft.y(), shaft.z());
        final double end = arm() + ARM / 2 + GAP;
        final Vec3 piston = new Vec3((rail + end) / 2 + 0.2, shaft.y() + 7, shaft.z() - BEHIND);
        final double face = rail - GAP - FOOT;
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("rail, left", left);
        named.put("rail, right", points.mirrored(left));
        named.put("shaft", shaft);
        return CAST.part(SteerMounts.GEAR, Group.STEERING, false, named, shapes.joined(List.of(
                shapes.box(new Vec3(rail - GAP - FOOT / 2, shaft.y() + 7, shaft.z() - BEHIND / 2), FOOT, 20, 20),
                shapes.drum(piston.minus(UP.times(LONG / 2)), piston.plus(UP.times(LONG / 2)),
                        Math.min(BORE, (rail - end) / 2 - 0.3)),
                shapes.drum(at(face + 1, shaft), at(end, shaft), NECK),
                shapes.box(new Vec3((face + end) / 2, shaft.y() + 1, shaft.z() - BEHIND / 2), face - end - 0.6, 7,
                        BEHIND),
                shapes.drum(at(face, shaft), at(arm() - ARM / 2 - 1.2, shaft), SHAFT),
                shapes.drum(piston.plus(UP.times(LONG / 2 - 1)), piston.plus(new Vec3(0, LONG / 2 + 4, -1)), 1.3))))
                .as(new AxleParts.SteeringGear());
    }

    /** The arm on it, straight down. */
    Part pitman() {
        final Vec3 shaft = points.shaft();
        final Vec3 ball = points.pitman();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("shaft", shaft);
        named.put("ball", ball);
        final Vec3 half = IN.times(ARM / 2);
        final Vec3 top = at(arm(), shaft);
        final Vec3 end = at(arm(), ball);
        return STEEL.part(PITMAN, Group.STEERING, false, named, shapes.joined(List.of(
                shapes.drum(top.minus(half), top.plus(half), HUB), shapes.drum(end.minus(half), end.plus(half), END),
                shapes.box(top.plus(end).times(0.5), ARM - 0.4, shaft.y() - ball.y(), 3.6))))
                .as(new AxleParts.PitmanArm());
    }

    /** The drag link. */
    Part drag() {
        final Vec3 from = points.pitman();
        final Vec3 to = points.arm();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("pitman arm", from);
        named.put("steering arm", to);
        final Mesh ball = new BallJoint(from, IN.times(-1), points.axle().rods().ball(), OUT + ARM / 2 + 1.6,
                shapes.round()).mesh();
        return STEEL.part(DRAG, Group.STEERING, false, named, shapes.joined(List.of(
                shapes.drum(from, to, points.axle().rods().round()), ball,
                new SteerKnuckle(points, shapes).ball(to)))).as(new AxleParts.DragLink());
    }

    /** The tie rod. */
    Part tie() {
        final Vec3 right = points.tie();
        final Vec3 left = points.mirrored(right);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("end, right", right);
        named.put("end, left", left);
        final SteerKnuckle carriers = new SteerKnuckle(points, shapes);
        return STEEL.part(TIE, Group.STEERING, false, named, shapes.joined(List.of(
                shapes.drum(left, right, points.axle().rods().round()), carriers.ball(right), carriers.ball(left))))
                .as(new AxleParts.TieRod());
    }

    /** How far out the arm's middle is, on the left. */
    private double arm() {
        return points.pitman().x() - OUT;
    }

    private Vec3 at(final double x, final Vec3 beside) {
        return new Vec3(x, beside.y(), beside.z());
    }
}
