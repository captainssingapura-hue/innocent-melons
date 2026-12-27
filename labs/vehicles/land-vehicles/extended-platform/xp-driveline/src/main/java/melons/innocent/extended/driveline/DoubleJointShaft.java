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
 * A propeller shaft with a double joint where it is driven and a single one where it drives. The double one is two
 * universal joints with a short coupling between them, kept bent by half each, so that what is after it turns as evenly
 * as what is before; so it may bend as far as it must, while the single one, pointed along the shaft, bends little.
 * Behind the double joint it slides in splines, as the axle comes nearer or goes further off.
 *
 * @param from    what it is driven by
 * @param to      what it drives, standing
 * @param between how far apart the middles of the double joint's two are
 * @param size    how big it is
 * @param shapes  what it is shaped with
 */
public record DoubleJointShaft(Flange from, Flange to, double between, ShaftSize size, Shapes shapes) {

    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    private static final int ROUND = 24;
    /** The ring round the coupling's middle, and how much longer than its tube a cone at the tube's end is. */
    private static final double RING = 1.4;
    private static final double CONE = 4;
    /** How often what the coupling's length does to where its middle is gets put right. */
    private static final int TRIES = 12;

    /**
     * How it lies.
     *
     * @param one   the middle of the double joint's first joint
     * @param two   the middle of its second
     * @param three the middle of the single one
     * @param way   the way the shaft runs from the second to the third
     */
    private record Lying(Vec3 one, Vec3 two, Vec3 three, Vec3 way) {

        double length() {
            return three.minus(two).length();
        }

        /** The way the coupling runs. */
        Vec3 coupling() {
            return two.minus(one).unit();
        }
    }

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

    /** The same, turned {@code turn} radians from there, as a screw going the way it runs is. */
    public Mesh mesh(final Flange now, final double turn) {
        final Joints by = joints();
        final Lying is = lying(now);
        final double yoke = size.joint().yoke();
        final Vec3 first = by.turned(new Vec3(1, 0, 0), from.way(), turn);
        final Vec3 across = is.coupling().cross(first).unit();
        final Vec3 pin = is.way().cross(across).unit();
        final Vec3 last = now.way().cross(pin).unit();
        final Vec3 half = is.two().minus(is.one()).times(0.5);
        final Vec3 middle = is.one().plus(half);
        final Vec3 ring = is.coupling().times(RING / 2);
        final double coupled = half.length() - RING / 2 + 0.1;
        return shapes.joined(List.of(by.plate(from), by.plate(now),
                by.yoke(is.one(), from.way().times(-1), first), by.spider(is.one(), first), by.spider(is.one(), across),
                by.yoke(is.one(), is.coupling(), across, coupled),
                by.sleeve(middle.minus(ring), middle.plus(ring), size.joint().plate(), size.joint().tip()),
                by.yoke(is.two(), is.coupling().times(-1), across, coupled), by.spider(is.two(), across),
                by.spider(is.two(), pin), by.yoke(is.two(), is.way(), pin),
                by.yoke(is.three(), is.way().times(-1), pin), by.spider(is.three(), pin), by.spider(is.three(), last),
                by.yoke(is.three(), now.way().times(-1), last), tube(is, yoke)));
    }

    /** All between its yokes: the sleeve, what slides in it, and the tube with a cone at each end. */
    private Mesh tube(final Lying is, final double yoke) {
        final Vec3 way = is.way();
        final double round = size.tube().round();
        final Vec3 begins = is.three().minus(way.times(lying(to).length() - size.from()));
        return shapes.joined(List.of(
                joints().sleeve(is.two().plus(way.times(yoke - 0.1)), is.two().plus(way.times(size.sleeve())),
                        size.splines() + 1, size.splines() + 0.05),
                shapes.drum(is.two().plus(way.times(yoke + slid(is))), begins, size.splines()),
                new Lathed(begins, way, List.of(new Spot(-0.6, 0.5), new Spot(-0.6, size.splines() + 0.5),
                        new Spot(CONE, round), new Spot(CONE, 0.5)), ROUND).mesh(),
                joints().sleeve(begins.plus(way.times(CONE - 0.1)), is.three().minus(way.times(yoke + CONE - 0.1)),
                        round, round - size.tube().wall()),
                new Lathed(is.three(), way.times(-1), List.of(new Spot(yoke - 0.1, 0.5), new Spot(yoke - 0.1,
                        round - 0.3), new Spot(yoke + CONE, round), new Spot(yoke + CONE, 0.5)), ROUND).mesh()));
    }

    /** How much longer it is than standing, what it drives being {@code now}: that much out of its sleeve. */
    public double slid(final Flange now) {
        return slid(lying(now));
    }

    private double slid(final Lying is) {
        return is.length() - lying(to).length();
    }

    /** How much of it is in its sleeve, what it drives being {@code now}. */
    public double held(final Flange now) {
        return size.sleeve() - size.joint().yoke() - Math.max(0, slid(now));
    }

    /** How far it may come together before the tube meets the sleeve. */
    public double room() {
        return size.from() - 0.6 - size.sleeve();
    }

    /** How far it bends, in degrees: at the double joint, by its two together, and at the single one. */
    public double[] bent(final Flange now) {
        final Vec3 way = lying(now).way();
        return new double[] {joints().angle(way, from.way()), joints().angle(way, now.way().times(-1))};
    }

    /** How far each of the double joint's two bends, in degrees: alike, so that it turns evenly. */
    double[] halves(final Flange now) {
        final Lying is = lying(now);
        return new double[] {joints().angle(is.coupling(), from.way()), joints().angle(is.coupling(), is.way())};
    }

    /** How many turns a minute it would whirl at between its double joint and its single one. */
    public double whirls() {
        return size.tube().whirls(lying(to).length());
    }

    /** How long it is from flange to flange, standing. */
    public double length() {
        return to.at().minus(from.at()).length();
    }

    /**
     * How it lies with what it drives {@code now}: the line it is driven on and its own meet in the middle of the
     * coupling, which leans half as much as they do.
     */
    private Lying lying(final Flange now) {
        final Vec3 one = joints().at(from);
        final Vec3 three = joints().at(now);
        Vec3 way = three.minus(one).unit();
        double off = between / 2;
        for (int k = 0; k < TRIES; k++) {
            way = three.minus(one.plus(from.way().times(off))).unit();
            off = between / 2 / Math.sqrt((1 + way.dot(from.way())) / 2);
        }
        return new Lying(one, one.plus(from.way().plus(way).times(off)), three, way);
    }

    private Joints joints() {
        return new Joints(size.joint(), shapes);
    }
}
