package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.BallJoint;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What turns with a truck's front wheel on its king pin, but for the wheel's own: the carrier, two ears on the pin over
 * and under the beam's end, a wall outboard of that and the spindle out of it, forged whole; under it the arm the tie
 * rod's ball is in, and over the left one the arm the drag link turns it by.
 *
 * @param points the axle's points
 * @param shapes what they are shaped with
 */
record SteerKnuckle(SteerPoints points, Shapes shapes) {

    /** What the arms are called. */
    static final String TIE_ARM = "front tie rod arm";
    static final String ARM = "steering arm";
    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double GAP = 0.05;
    /** The wall: how far out from the pin's middle it begins, how thick and how wide it is. */
    private static final double WALL = 7;
    private static final double THICK = 4.8;
    private static final double WIDE = 15;
    /** The ears: how far round about the pin, and how far out into the wall they reach. */
    private static final double EAR = 5.4;
    private static final double REACH = 8.8;
    /** How long the lug the caliper is on is. */
    private static final double LONG = 5;
    /** The arms: how thick the pad each is bolted on by is, how far round it, the arm and the boss on its end. */
    private static final double PAD = 3;
    private static final double PAD_ROUND = 4.4;
    private static final double BAR = 1.9;
    private static final double BOSS = 2.6;
    /** How far a ball is from the middle of the boss it is in. */
    private static final double STUD = 4.4;

    /** The carrier. */
    Part carrier() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("king pin", points.pin());
        named.put("hub", points.hub());
        named.put("caliper", points.caliper());
        named.put("tie rod arm", under());
        named.put("steering arm", over());
        return MADE.part("front wheel carrier", Group.CARRIERS, true, named, shapes.joined(meshes()))
                .as(new AxleParts.WheelCarrier());
    }

    /** It as its closed forms. */
    List<Mesh> meshes() {
        final KingPins pins = points.axle().pins();
        final double from = points.pin().x() + WALL;
        final double top = pins.top() - 0.2;
        final double bottom = pins.bottom() - 0.2;
        final Vec3 lug = points.caliper();
        final Vec3 axle = new Vec3(lug.x(), points.wheel().y(), points.wheel().z());
        return List.of(ear(pins.high() / 2 + pins.gap() + pins.ear() / 2), ear(-pins.bottom() + pins.ear() / 2),
                shapes.box(points.at(from + THICK / 2, (top - bottom) / 2, 0), THICK, top + bottom, WIDE),
                points.axle().hub().spindle(points.wheel(), points.wheel().x() - from - THICK / 2),
                shapes.drum(lug.plus(axle.minus(lug).unit().times(LONG)), lug, SteerPoints.LUG));
    }

    /** One of its ears, its middle {@code up} along the pin. */
    private Mesh ear(final double up) {
        final KingPins pins = points.axle().pins();
        final Vec3 axis = points.upright();
        final Vec3 out = axis.cross(AHEAD).unit();
        final Outlines outlines = new Outlines(shapes.round());
        return new Plate(outlines.tab(WIDE - 1, REACH, EAR), List.of(outlines.circle(new Spot(0, REACH),
                pins.round() + GAP)), points.pin(up).plus(out.times(REACH)), axis.cross(out).unit(), out.times(-1),
                pins.ear()).mesh();
    }

    /** The arm under it to the tie rod. */
    Part tieArm() {
        final Vec3 from = under();
        final Vec3 ball = points.tie();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("carrier", from);
        named.put("ball", ball);
        return MADE.part(TIE_ARM, Group.STEERING, true, named, arm(from, -1, ball)).as(new AxleParts.SteeringArm());
    }

    /** The arm over the left one to the drag link. */
    Part arm() {
        final Vec3 from = points.mirrored(over());
        final Vec3 ball = points.arm();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("carrier, left", from);
        named.put("carrier, right", over());
        named.put("ball", ball);
        return MADE.part(ARM, Group.STEERING, false, named, arm(from, 1, ball)).as(new AxleParts.SteeringArm());
    }

    /** An arm bolted on at {@code from}, over it ({@code up} 1) or under it, its boss over {@code ball}. */
    private Mesh arm(final Vec3 from, final int up, final Vec3 ball) {
        final Vec3 right = points.upright();
        final Vec3 way = (from.x() > 0 ? right : points.mirrored(right)).times(up);
        final Vec3 boss = ball.plus(new Vec3(0, STUD, 0));
        final Vec3 pad = from.plus(way.times(GAP));
        final List<Mesh> made = new ArrayList<>(List.of(shapes.drum(pad, pad.plus(way.times(PAD)), PAD_ROUND),
                shapes.capsule(from.plus(way.times(PAD / 2 + 0.8)), boss, BAR),
                shapes.drum(boss.minus(new Vec3(0, 1.6, 0)), boss.plus(new Vec3(0, 1.6, 0)), BOSS)));
        return shapes.joined(made);
    }

    /** A ball at {@code ball} with its stud up through an arm's boss. */
    Mesh ball(final Vec3 ball) {
        return new BallJoint(ball, new Vec3(0, 1, 0), points.axle().rods().ball(), STUD + 3.4, shapes.round()).mesh();
    }

    /** The top of its upper ear, and the bottom of its lower. */
    private Vec3 over() {
        return points.pin(points.axle().pins().top());
    }

    private Vec3 under() {
        return points.pin(-points.axle().pins().bottom());
    }
}
