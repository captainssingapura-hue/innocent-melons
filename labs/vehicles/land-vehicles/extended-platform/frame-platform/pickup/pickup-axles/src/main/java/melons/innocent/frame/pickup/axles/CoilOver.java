package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Coil;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.extended.rear.CoilSpring;
import melons.innocent.frame.axles.BumpStop;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.SpringTower;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A front corner's damper and the coil round it, said as the right ones: the damper, steel, from its eye in the lower
 * wishbone's fork up to its mount, which is held up under the tower by three studs; and the coil, from the seat on the
 * damper's body up under the mount; and the rubber stop round its rod.
 *
 * @param points the axle's points
 * @param shapes what they are shaped with
 */
record CoilOver(FrontPoints points, Shapes shapes) {

    /** A coil's two ends: the middle of its seat, and of its top. */
    record Ends(Vec3 seat, Vec3 top) {
    }

    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    private static final int ROUND = 24;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    /** How far under its top, along it: the coil's top, the damper's body's top, the coil's seat. */
    private static final double COIL_TOP = 4;
    private static final double BODY_TOP = 14.5;
    private static final double SEAT = 31;
    private static final double BODY = 3;
    /** How far up from its eye the body begins, clear of the fork. */
    private static final double NECK = 4;
    private static final double ROD = 1;
    private static final double REACH = 5;
    /** Its stop, reached with the wheel some eight up. */
    private static final BumpStop STOP = new BumpStop(5.9, 2.4, 1.05);
    private static final double WIRE = 0.7;
    private static final double TURNS = 7;
    /** Its mount: how round, how thick, and how far its studs stand up through the tower. */
    private static final double MOUNT = 6.3;
    private static final double MOUNT_THICK = 1.1;
    private static final double STUD = 0.45;
    private static final double STUD_UP = 2;

    /** The damper, its mount on it. */
    Part damper() {
        final Ends ends = ends(points.damperFoot());
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", points.damperFoot());
        named.put("spring seat", ends.seat());
        named.put("spring top", ends.top());
        named.put("top", points.damperTop());
        return MADE.part("front damper", Group.DAMPERS, true, named, damper(points.damperFoot()))
                .as(new AxleParts.Damper());
    }

    /** The damper's form with its foot at {@code foot}: its body as long as it is, its rod in or out of it. */
    Mesh damper(final Vec3 foot) {
        final Vec3 top = points.damperTop();
        final Vec3 way = top.minus(foot).unit();
        final Vec3 under = top.minus(UP.times(points.frame().thick().of(new FrameParts.SpringTower()) + 0.05));
        final List<Mesh> made = new ArrayList<>(List.of(
                new Sleeve(foot, new Vec3(0, 0, 1), 4.7, 2.1, 0.75, ROUND).mesh(),
                shapes.drum(foot.plus(way.times(1.4)), foot.plus(way.times(NECK + 0.5)), 2),
                shapes.drum(foot.plus(way.times(NECK)), over(foot, BODY_TOP), BODY),
                shapes.drum(over(foot, BODY_TOP + 0.5), under(foot, 1.5), ROD),
                shapes.drum(over(foot, SEAT + 0.9), over(foot, SEAT), REACH + WIRE),
                shapes.drum(under(foot, COIL_TOP), under(foot, COIL_TOP - 0.7), REACH + WIRE),
                shapes.drum(under(foot, COIL_TOP - 0.6), under(foot, 2.6), REACH - 1.4),
                shapes.drum(under.minus(UP.times(MOUNT_THICK)), under, MOUNT)));
        final SpringTower tower = points.frame().suspension().tower();
        for (int k = 0; k < 3; k++) {
            final double turn = 2 * Math.PI * k / 3;
            final Vec3 off = new Vec3(Math.cos(turn), 0, Math.sin(turn)).times(tower.bolts());
            made.add(shapes.drum(under.plus(off).minus(UP.times(0.3)), top.plus(off).plus(UP.times(STUD_UP)), STUD));
        }
        return shapes.joined(made);
    }

    /** The rubber stop round its rod, under its mount, which its body comes up against. */
    Part stop() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("top", under(points.damperFoot(), COIL_TOP));
        return new Making(new Made(Material.RUBBER, true)).part("front bump stop", Group.DAMPERS, true, named,
                stop(points.damperFoot())).as(new AxleParts.BumpStop());
    }

    /** The stop's form with the damper's foot at {@code foot}. */
    Mesh stop(final Vec3 foot) {
        return STOP.mesh(under(foot, COIL_TOP + 0.05), foot.minus(points.damperTop()).unit(),
                room(foot.minus(points.damperTop()).length()));
    }

    /** How much of the stop's length is squeezed out of it, the damper {@code long1} from its foot to its top. */
    double squeezed(final double long1) {
        return STOP.squeezed(room(long1));
    }

    private double room(final double long1) {
        return BODY_TOP - COIL_TOP - 0.05 - (points.damperTop().minus(points.damperFoot()).length() - long1);
    }

    /** The coil. */
    Part spring() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final Ends ends = ends(points.damperFoot());
        named.put("seat", ends.seat());
        named.put("top", ends.top());
        return MADE.part("front coil spring", Group.SPRINGS, true, named,
                new Coil(ends.seat(), ends.top(), REACH, WIRE, TURNS).mesh(new Shapes(12)))
                .as(new AxleParts.CoilSpring());
    }

    /** How stiff the coil is, in newtons to the millimetre: its closed turns, which do not give, left out. */
    double stiffness() {
        return new CoilSpring(REACH, WIRE, TURNS).stiffness();
    }

    /** The bolt through its eye and the wishbone's fork. */
    Part bolt() {
        final Vec3 foot = points.damperFoot();
        final Vec3 along = new Vec3(0, 0, 1);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", foot);
        return new Making(new Made(Material.STEEL, true)).part("front damper bolt", Group.DAMPERS, true, named,
                shapes.joined(List.of(shapes.drum(foot.minus(along.times(4.9)), foot.plus(along.times(4.5)), 0.65),
                        new Shapes(6).drum(foot.minus(along.times(4.7)), foot.minus(along.times(3.7)), 1.3),
                        new Shapes(6).drum(foot.plus(along.times(3.7)), foot.plus(along.times(4.5)), 1.3))))
                .as(new AxleParts.DamperBolt());
    }

    /** Where the coil sits and what it is up against, the damper's foot at {@code foot}. */
    Ends ends(final Vec3 foot) {
        return new Ends(over(foot, SEAT), under(foot, COIL_TOP));
    }

    /** The place on its rod {@code by} under its top, its foot at {@code foot}. */
    private Vec3 under(final Vec3 foot, final double by) {
        final Vec3 top = points.damperTop();
        return top.plus(foot.minus(top).unit().times(by));
    }

    /** The place on its body that is {@code by} under its top as it stands. */
    private Vec3 over(final Vec3 foot, final double by) {
        final Vec3 top = points.damperTop();
        return under(foot, by + foot.minus(top).length() - points.damperFoot().minus(top).length());
    }
}
