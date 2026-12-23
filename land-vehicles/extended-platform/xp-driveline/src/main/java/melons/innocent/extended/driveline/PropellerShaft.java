package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Clevis;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A propeller shaft from one flange to another: a universal joint at each end, two yokes crossed on a spider, the outer
 * bolted to its flange; a steel tube between them; and splines in the front yoke's sleeve, which it slides in as the
 * axle comes nearer or goes further off.
 *
 * @param from   what it is driven by
 * @param to     what it drives, standing
 * @param round  how far out its tube reaches
 * @param shapes what it is shaped with
 */
public record PropellerShaft(Flange from, Flange to, double round, Shapes shapes) {

    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    private static final double WALL = 0.21;
    /** How far a joint's middle is from its flange. */
    private static final double JOINT = 6;
    /** The yokes: how far apart their ears are, how thick and how wide, how far round their tips; the spider's pins. */
    private static final double APART = 4.6;
    private static final double EAR = 1.2;
    private static final double TIP = 1.7;
    private static final double PIN = 0.9;
    private static final double WIDE = 5;
    private static final double YOKE = 4.8;
    /** The sleeve, how far from the joint it reaches; the splines in it, and where the tube begins, standing. */
    private static final double SLEEVE = 15;
    private static final double SPLINES = 1.9;
    private static final double TUBE = 18;
    /** Steel's stiffness and its weight, in newtons to the square metre and kilograms to the cubic. */
    private static final double STEEL = 2.06e11;
    private static final double DENSE = 7850;

    /** It, called {@code name}. */
    public Part part(final String name) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("driven by", from.at());
        named.put("drives", to.at());
        return MADE.part(name, Group.DRIVELINE, false, named, mesh(to)).as(new DriveParts.PropellerShaft());
    }

    /** Its form, what it drives being {@code now}. */
    public Mesh mesh(final Flange now) {
        return mesh(now, 0);
    }

    /**
     * The same, turned {@code turn} radians from there, as a screw going from what drives it to what it drives is. A
     * joint that bends turns what is after it unevenly, now ahead and now behind, twice each turn: as its two pins stay
     * square to each other, so does this.
     */
    public Mesh mesh(final Flange now, final double turn) {
        final Vec3 front = joint(from);
        final Vec3 back = joint(now);
        final Vec3 way = back.minus(front).unit();
        final Vec3 first = turned(new Vec3(1, 0, 0), from.way(), turn);
        final Vec3 pin = way.cross(first).unit();
        final Vec3 last = now.way().cross(pin).unit();
        final Vec3 tube = back.minus(way.times(length(to) - TUBE));
        return shapes.joined(List.of(shapes.drum(from.at(), from.at().plus(from.way().times(1.2)), 4.8),
                shapes.drum(now.at(), now.at().plus(now.way().times(1.2)), 4.8),
                yoke(front, from.way().times(-1), first), yoke(front, way, pin),
                spider(front, first), spider(front, pin),
                yoke(back, now.way().times(-1), last), yoke(back, way.times(-1), pin),
                spider(back, last), spider(back, pin),
                sleeve(front.plus(way.times(YOKE - 0.1)), front.plus(way.times(SLEEVE)), 2.9, SPLINES + 0.05),
                shapes.drum(front.plus(way.times(YOKE + 1.5)).plus(way.times(slid(now))), tube, SPLINES),
                new Lathed(tube, way, List.of(new Spot(-0.6, 0.5),
                        new Spot(-0.6, 2.4),
                        new Spot(4, round),
                        new Spot(4, 0.5)), 24).mesh(),
                sleeve(tube.plus(way.times(3.9)), back.minus(way.times(8.9)), round, round - WALL),
                new Lathed(back, way.times(-1), List.of(new Spot(YOKE - 0.1, 0.5),
                        new Spot(YOKE - 0.1, 3.2),
                        new Spot(9, round),
                        new Spot(9, 0.5)), 24).mesh()));
    }

    /** {@code v}, square to {@code about}, turned {@code by} about it. */
    private Vec3 turned(final Vec3 v, final Vec3 about, final double by) {
        return v.times(Math.cos(by)).plus(about.cross(v).times(Math.sin(by)));
    }

    /** How much longer it is than standing, what it drives being {@code now}: that much out of its sleeve. */
    public double slid(final Flange now) {
        return length(now) - length(to);
    }

    /** How far it bends at each joint, in degrees, the front one first. */
    public double[] bent(final Flange now) {
        final Vec3 way = joint(now).minus(joint(from)).unit();
        return new double[] {angle(way, from.way()), angle(way, now.way().times(-1))};
    }

    /** How many turns a minute its tube, held at its joints, would whirl at: it must never turn as fast. */
    public double whirls() {
        final double out = round / 100;
        final double in = out - WALL / 100;
        final double gyration = Math.sqrt(out * out + in * in) / 2;
        final double long1 = length(to) / 100;
        return 60 * Math.PI / 2 * Math.sqrt(STEEL / DENSE) * gyration / (long1 * long1);
    }

    /** From joint to joint. */
    private double length(final Flange now) {
        return joint(now).minus(joint(from)).length();
    }

    private Vec3 joint(final Flange flange) {
        return flange.at().plus(flange.way().times(JOINT));
    }

    private double angle(final Vec3 a, final Vec3 b) {
        return Math.toDegrees(Math.acos(Math.min(1, a.dot(b) / a.length() / b.length())));
    }

    /** A yoke about {@code joint}, out {@code way} from it, its ears on pins along {@code pin}. */
    private Mesh yoke(final Vec3 joint, final Vec3 way, final Vec3 pin) {
        return new Clevis(joint, joint.plus(way.times(YOKE)), pin, APART, EAR, TIP, PIN, WIDE, 24).mesh();
    }

    private Mesh spider(final Vec3 joint, final Vec3 pin) {
        final Vec3 reach = pin.times(APART / 2 + EAR);
        return shapes.drum(joint.minus(reach), joint.plus(reach), PIN);
    }

    private Mesh sleeve(final Vec3 a, final Vec3 b, final double outer, final double inner) {
        return new Sleeve(a.plus(b).times(0.5), b.minus(a), b.minus(a).length(), outer, inner, 24).mesh();
    }
}
