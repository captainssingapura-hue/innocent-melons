package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Shapes;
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
 * @param size   how big it is
 * @param shapes what it is shaped with
 */
public record PropellerShaft(Flange from, Flange to, ShaftSize size, Shapes shapes) {

    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    /** How much further than its yoke the cone at its tube's end reaches. */
    private static final double CONE = 4.2;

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
        final Joints by = joints();
        final double yoke = size.joint().yoke();
        final double round = size.tube().round();
        final Vec3 front = joint(from);
        final Vec3 back = joint(now);
        final Vec3 way = back.minus(front).unit();
        final Vec3 first = by.turned(new Vec3(1, 0, 0), from.way(), turn);
        final Vec3 pin = way.cross(first).unit();
        final Vec3 last = now.way().cross(pin).unit();
        final Vec3 tube = back.minus(way.times(length(to) - size.from()));
        return shapes.joined(List.of(by.plate(from), by.plate(now),
                by.yoke(front, from.way().times(-1), first), by.yoke(front, way, pin),
                by.spider(front, first), by.spider(front, pin),
                by.yoke(back, now.way().times(-1), last), by.yoke(back, way.times(-1), pin),
                by.spider(back, last), by.spider(back, pin),
                by.sleeve(front.plus(way.times(yoke - 0.1)), front.plus(way.times(size.sleeve())),
                        size.splines() + 1, size.splines() + 0.05),
                shapes.drum(front.plus(way.times(yoke + 1.5)).plus(way.times(slid(now))), tube, size.splines()),
                new Lathed(tube, way, List.of(new Spot(-0.6, 0.5),
                        new Spot(-0.6, size.splines() + 0.5),
                        new Spot(4, round),
                        new Spot(4, 0.5)), 24).mesh(),
                by.sleeve(tube.plus(way.times(3.9)), back.minus(way.times(yoke + CONE - 0.1)), round,
                        round - size.tube().wall()),
                new Lathed(back, way.times(-1), List.of(new Spot(yoke - 0.1, 0.5),
                        new Spot(yoke - 0.1, size.joint().tip() + 1.5),
                        new Spot(yoke + CONE, round),
                        new Spot(yoke + CONE, 0.5)), 24).mesh()));
    }

    /** How much longer it is than standing, what it drives being {@code now}: that much out of its sleeve. */
    public double slid(final Flange now) {
        return length(now) - length(to);
    }

    /** How far it bends at each joint, in degrees, the front one first. */
    public double[] bent(final Flange now) {
        final Vec3 way = joint(now).minus(joint(from)).unit();
        return new double[] {joints().angle(way, from.way()), joints().angle(way, now.way().times(-1))};
    }

    /** How many turns a minute its tube, held at its joints, would whirl at: it must never turn as fast. */
    public double whirls() {
        return size.tube().whirls(length(to));
    }

    /** From joint to joint. */
    private double length(final Flange now) {
        return joint(now).minus(joint(from)).length();
    }

    private Vec3 joint(final Flange flange) {
        return joints().at(flange);
    }

    private Joints joints() {
        return new Joints(size.joint(), shapes);
    }
}
