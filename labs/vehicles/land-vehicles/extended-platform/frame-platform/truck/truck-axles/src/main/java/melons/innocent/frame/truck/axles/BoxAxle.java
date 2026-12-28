package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.GearCase;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Mirrored;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Clevis;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The housing of one of a truck's driven rear axles, welded up: the case round its gears, a square hollow arm out of
 * each side of that, deeper toward it, and at its end the plate the brake is bolted to and the hollow spindle the hub
 * turns on; pads for the springs, lugs for the dampers and a post for the rod across.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record BoxAxle(TandemPoints points, Shapes shapes) {

    /** What it is called, after which axle's it is. */
    static final String NAME = "axle housing";
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final double OVERLAP = 0.1;
    /** The plate the caliper is bolted to: how thick, and how far short of the caliper it ends. */
    private static final double TORQUE = 2.4;
    private static final double SHORT = 0.05;
    /** How long its spring pads are, and how much wider than the leaves. */
    private static final double PAD = 13;
    private static final double EARS = 1.2;

    /** It. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        both(named, "pad", points.seat());
        both(named, "hub", points.hub());
        both(named, "caliper", points.caliper());
        both(named, "damper", points.damperFoot());
        named.put("rod", points.rodFoot());
        named.put(AxleGears.HELD, new GearCase(points.geared(), shapes).held());
        named.put(AxleGears.MIDDLE, points.at(0, 0, 0));
        final List<Mesh> made = new ArrayList<>();
        if (points.first()) {
            final Divider divider = new Divider(points, shapes);
            made.addAll(divider.around().forms());
            divider.held().forEach(named::put);
        } else {
            made.addAll(new GearCase(points.geared(), shapes).forms());
        }
        for (final int side : List.of(1, -1)) {
            made.addAll(arm(side));
        }
        made.add(new Clevis(points.rodFoot(), points.at(points.axle().rod(), 8.4, points.rodFoot().z()
                - points.at(0, 0, 0).z()), ALONG, points.mounts().rod().apart(), EARS, points.mounts().rod().round(),
                points.mounts().rod().bolt(), 12, shapes.round()).mesh());
        return new Making(new Made(Material.STEEL, false)).part(points.called() + NAME, Group.DRIVELINE, false, named,
                shapes.joined(made)).as(new DriveParts.LiveAxle());
    }

    private List<Mesh> arm(final int side) {
        final TandemAxle.Box box = points.axle().box();
        final double in = points.axle().housing().side() - OVERLAP;
        final double wall = box.wall();
        final double tall = box.tall() - box.half();
        final List<Mesh> made = new ArrayList<>();
        for (final int up : List.of(1, -1)) {
            made.add(slab(side, List.of(new Spot(in, up * (box.half() + tall)), new Spot(box.from(), up * box.half()),
                    new Spot(box.end(), up * box.half()), new Spot(box.end(), up * (box.half() - wall)),
                    new Spot(box.from(), up * (box.half() - wall)), new Spot(in, up * (box.half() + tall - wall))),
                    0, 2 * box.half()));
        }
        final double inside = box.half() - wall + OVERLAP / 2;
        for (final int ahead : List.of(1, -1)) {
            made.add(slab(side, List.of(new Spot(in, -inside - tall), new Spot(box.from(), -inside),
                    new Spot(box.end(), -inside), new Spot(box.end(), inside), new Spot(box.from(), inside),
                    new Spot(in, inside + tall)), ahead * (box.half() - wall / 2 - OVERLAP / 5), wall));
        }
        made.add(new Sleeve(points.at(side * (box.end() + TORQUE / 2 - OVERLAP), 0, 0), ACROSS, TORQUE,
                points.axle().brake().in() - SHORT, points.axle().hub().bore(), 48).mesh());
        final Mesh spindle = points.axle().hub().spindle(points.inner(), points.inner().x() - box.end() + OVERLAP);
        made.add(side > 0 ? spindle : new Mirrored(spindle).mesh());
        made.add(shapes.box(points.at(side * points.seat().x(), box.half() + TrailingLeaf.PAD / 2, 0),
                points.axle().leaf().wide() + 0.6, TrailingLeaf.PAD + OVERLAP - 0.1, PAD));
        final Vec3 foot = points.damperFoot();
        made.add(new Clevis(new Vec3(side * foot.x(), foot.y(), foot.z()), points.at(side * foot.x(), 0,
                box.half() - OVERLAP), ACROSS, points.axle().damper().wide() + 0.1, EARS, points.axle().damper().eye(),
                points.axle().damper().bolt() + 0.05, 7, shapes.round()).mesh());
        return made;
    }

    /** Something flat drawn out and up, {@code thick} through along the truck about {@code along}. */
    private Mesh slab(final int side, final List<Spot> outline, final double along, final double thick) {
        return new Plate(outline, List.of(), points.at(0, 0, along), ACROSS.times(side), UP, thick).mesh();
    }

    private void both(final Map<String, Vec3> named, final String name, final Vec3 at) {
        named.put(name + ", right", at);
        named.put(name + ", left", points.mirrored(at));
    }
}
