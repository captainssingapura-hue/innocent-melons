package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.spec.ArmBracket;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.extended.corner.LinkForms;
import melons.innocent.extended.corner.Making;
import melons.innocent.vehiclelab.forms.BallJoint;
import melons.innocent.vehiclelab.forms.Clevis;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The front axle's two wishbones each side, said as the right ones, of aluminium, bare: each two legs of I section, as
 * the GLM's links are, from a bush in each of its brackets out to one ball joint in the wheel's carrier. The lower one
 * is the stouter: a web between its legs, a fork on the rear one for the damper's foot, and a small one
 * on the front one for the anti-roll bar's link. Each hinge's bolts are a
 * part of their own, steel.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record Wishbones(FrontPoints points, Shapes shapes) {

    private static final Making CAST = new Making(new Made(Material.ALUMINIUM, true));
    private static final Making STEEL = new Making(new Made(Material.STEEL, true));
    private static final int ROUND = 24;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final LinkForms.Beam UPPER = new LinkForms.Beam(2.2, 2.8, 0.8, 0.6);
    private static final LinkForms.Beam LOWER = new LinkForms.Beam(4.2, 4.4, 1.2, 0.9);
    /** What is left between a bush and each of its bracket's cheeks. */
    private static final double SLACK = 0.15;
    /** How thick a hinge bolt's head is, toward the other bush, and its nut; how far it stands out of that. */
    private static final double HEAD = 0.6;
    private static final double NUT = 1.1;
    private static final double PROUD = 0.5;
    /** How much less round it is than its hole. */
    private static final double LOOSE = 0.1;

    /** The upper one: slim, its legs clear of the tower's, wherever it swings, before they come in. */
    Part upper() {
        final List<Vec3> hinge = points.upperHinge();
        final Vec3 ball = points.upperBall();
        final List<Mesh> made = new ArrayList<>();
        made.add(leg(List.of(hinge.getFirst().plus(new Vec3(2, 0, 0)), hinge.getFirst().plus(new Vec3(8.3, -0.6, -0.4)),
                hinge.getFirst().plus(new Vec3(15, -1.1, -7)), ball.plus(new Vec3(-1, 0, 1.7))), UPPER));
        made.add(leg(List.of(hinge.getLast().plus(new Vec3(2, 0, 0)), hinge.getLast().plus(new Vec3(8.3, 0.2, 0.2)),
                hinge.getLast().plus(new Vec3(15, 0.4, 4.2)), ball.plus(new Vec3(-1, 0, -1.7))), UPPER));
        made.addAll(eyes(points.frame().suspension().upper(), hinge, 2.4, 1.5));
        made.add(new Sleeve(ball, UP, 3, 2.3, 1.2, ROUND).mesh());
        made.add(new BallJoint(ball, UP.times(-1), 1.4, 5, ROUND).mesh());
        return CAST.part("front upper wishbone", Group.LINKS, true, named(hinge, ball), shapes.joined(made))
                .as(new AxleParts.UpperWishbone());
    }

    /** The lower one, which the wheel's load comes in by and the damper stands on. */
    Part lower() {
        final List<Vec3> hinge = points.lowerHinge();
        final Vec3 ball = points.lowerBall();
        final Vec3 foot = points.damperFoot();
        final Vec3 under = new Vec3(foot.x(), foot.y() - 4.7, foot.z());
        final List<Mesh> made = new ArrayList<>();
        made.add(leg(List.of(hinge.getFirst().plus(new Vec3(1.85, -0.2, 0)),
                hinge.getFirst().plus(new Vec3(9.5, -1.4, -2.3)), hinge.getFirst().plus(new Vec3(23.5, -3.7, -13.3)),
                ball.plus(new Vec3(-2, 0.3, 1.2))), LOWER));
        made.add(leg(List.of(hinge.getLast().plus(new Vec3(1.85, -0.2, 0)), hinge.getLast().plus(new Vec3(12, -2, 1.2)),
                under, ball.plus(new Vec3(-2, 0.3, -1.2))), LOWER));
        made.addAll(eyes(points.frame().suspension().lower(), hinge, 2.8, 1.7));
        made.add(web(hinge, ball));
        made.add(new Clevis(foot, under, ALONG, 5, 1.1, 2.4, 0.75, 5, ROUND).mesh());
        final Vec3 link = points.antiRollLink();
        final Vec3 pin = new Vec3(2.6, 0, 0);
        made.add(new Clevis(link, link.minus(UP.times(3.4)), new Vec3(1, 0, 0), 3.4, 0.7, 1.5, 0.75, 3, ROUND).mesh());
        made.add(shapes.drum(link.minus(pin), link.plus(pin), 0.75));
        made.add(new Sleeve(ball, UP, 3.6, 2.9, 1.6, ROUND).mesh());
        made.add(new BallJoint(ball, UP, 1.8, 7, ROUND).mesh());
        final Map<String, Vec3> named = named(hinge, ball);
        named.put("damper", foot);
        named.put("anti-roll link", link);
        return CAST.part("front lower wishbone", Group.LINKS, true, named, shapes.joined(made))
                .as(new AxleParts.LowerWishbone());
    }

    /** The upper hinge's bolts. */
    Part upperBolts() {
        return bolts("front upper wishbone bolts", points.frame().suspension().upper(), points.upperHinge());
    }

    /** The lower's. */
    Part lowerBolts() {
        return bolts("front lower wishbone bolts", points.frame().suspension().lower(), points.lowerHinge());
    }

    /** Each hinge's bolt, through both its bracket's cheeks and its bush, its head on the side toward the other. */
    private Part bolts(final String name, final List<ArmBracket> brackets, final List<Vec3> hinge) {
        final List<Mesh> made = new ArrayList<>();
        for (int k = 0; k < brackets.size(); k++) {
            final ArmBracket bracket = brackets.get(k);
            final double cheek = bracket.between() / 2 + points.frame().thick().of(bracket.kind()) + 0.05;
            final double round = bracket.bolt() / 2 - LOOSE;
            final Vec3 at = hinge.get(k);
            final Vec3 off = ALONG.times(k == 0 ? 1 : -1);
            final Shapes six = new Shapes(6);
            made.add(shapes.drum(at.minus(off.times(cheek)), at.plus(off.times(cheek + NUT + PROUD)), round));
            made.add(six.drum(at.minus(off.times(cheek + HEAD)), at.minus(off.times(cheek)), 2 * round));
            made.add(six.drum(at.plus(off.times(cheek)), at.plus(off.times(cheek + NUT)), 2 * round));
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front bush", hinge.getFirst());
        named.put("rear bush", hinge.getLast());
        return STEEL.part(name, Group.LINKS, true, named, shapes.joined(made)).as(new AxleParts.WishboneBolts());
    }

    private Map<String, Vec3> named(final List<Vec3> hinge, final Vec3 ball) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front bush", hinge.getFirst());
        named.put("rear bush", hinge.getLast());
        named.put("ball", ball);
        return named;
    }

    private Mesh leg(final List<Vec3> through, final LinkForms.Beam beam) {
        final List<Spot> section = new Outlines(ROUND).ibeam(beam.wide(), beam.high(), beam.web(), beam.flange());
        return new Profiled(new Course(through, 8), through.stream().map(p -> section).toList()).mesh();
    }

    /** Its two bushes' eyes, each as long as its bracket has room for. */
    private List<Mesh> eyes(final List<ArmBracket> brackets, final List<Vec3> hinge, final double outer,
                            final double inner) {
        final List<Mesh> made = new ArrayList<>();
        for (int k = 0; k < brackets.size(); k++) {
            made.add(new Sleeve(hinge.get(k), ALONG, brackets.get(k).between() - 2 * SLACK, outer, inner, ROUND).mesh());
        }
        return made;
    }

    /** The lower one's web, between its legs, holed. */
    private Mesh web(final List<Vec3> hinge, final Vec3 ball) {
        final Vec3 middle = hinge.getFirst().plus(hinge.getLast()).times(0.5);
        final Vec3 level = new Vec3(ball.x() - middle.x(), ball.y() - middle.y(), 0);
        final Vec3 out = level.unit();
        final double reach = level.length();
        final double ahead = ball.z();
        return new Plate(List.of(new Spot(reach - 26, -11.5), new Spot(reach - 13, -9), new Spot(reach - 3, ahead - 2),
                new Spot(reach - 3, ahead + 2), new Spot(reach - 14, 11.2), new Spot(reach - 26, 20)),
                List.of(new Outlines(ROUND).circle(new Spot(reach - 18.5, 2), 4.2)),
                new Vec3(middle.x(), middle.y(), 0), out, ALONG, 1).mesh();
    }
}
