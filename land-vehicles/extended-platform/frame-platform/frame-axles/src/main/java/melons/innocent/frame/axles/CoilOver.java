package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.SpringTower;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.extended.corner.Coil;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.rear.CoilSpring;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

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
        final Vec3 foot = points.damperFoot();
        final Vec3 top = points.damperTop();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", foot);
        named.put("spring seat", down(SEAT));
        named.put("spring top", down(COIL_TOP));
        named.put("top", top);
        final Vec3 way = top.minus(foot).unit();
        final Vec3 under = top.minus(UP.times(points.frame().thick().of(new FrameParts.SpringTower()) + 0.05));
        final List<Mesh> made = new ArrayList<>(List.of(
                new Sleeve(foot, new Vec3(0, 0, 1), 4.7, 2.1, 0.75, ROUND).mesh(),
                shapes.drum(foot.plus(way.times(1.4)), foot.plus(way.times(NECK + 0.5)), 2),
                shapes.drum(foot.plus(way.times(NECK)), down(BODY_TOP), BODY),
                shapes.drum(down(BODY_TOP + 0.5), down(1.5), ROD),
                shapes.drum(down(SEAT + 0.9), down(SEAT), REACH + WIRE),
                shapes.drum(down(COIL_TOP), down(COIL_TOP - 0.7), REACH + WIRE),
                shapes.drum(down(COIL_TOP - 0.6), down(2.6), REACH - 1.4),
                shapes.drum(under.minus(UP.times(MOUNT_THICK)), under, MOUNT)));
        final SpringTower tower = points.frame().suspension().tower();
        for (int k = 0; k < 3; k++) {
            final double turn = 2 * Math.PI * k / 3;
            final Vec3 off = new Vec3(Math.cos(turn), 0, Math.sin(turn)).times(tower.bolts());
            made.add(shapes.drum(under.plus(off).minus(UP.times(0.3)), top.plus(off).plus(UP.times(STUD_UP)), STUD));
        }
        return MADE.part("front damper", Group.DAMPERS, true, named, shapes.joined(made));
    }

    /** The rubber stop round its rod, under its mount, which its body comes up against. */
    Part stop() {
        final Vec3 top = points.damperTop();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("top", down(COIL_TOP));
        return new Making(new Made(Material.RUBBER, true)).part("front bump stop", Group.DAMPERS, true, named,
                STOP.mesh(down(COIL_TOP + 0.05), points.damperFoot().minus(top).unit(), STOP.length()));
    }

    /** How much of the stop's length is squeezed out of it, the damper {@code long1} from its foot to its top. */
    double squeezed(final double long1) {
        final double shorter = points.damperTop().minus(points.damperFoot()).length() - long1;
        return STOP.squeezed(BODY_TOP - COIL_TOP - 0.05 - shorter);
    }

    /** The coil. */
    Part spring() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("seat", down(SEAT));
        named.put("top", down(COIL_TOP));
        return MADE.part("front coil spring", Group.SPRINGS, true, named,
                new Coil(down(SEAT), down(COIL_TOP), REACH, WIRE, TURNS).mesh(new Shapes(12)));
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
                        new Shapes(6).drum(foot.plus(along.times(3.7)), foot.plus(along.times(4.5)), 1.3))));
    }

    /** The place {@code by} under its top, along it. */
    private Vec3 down(final double by) {
        final Vec3 top = points.damperTop();
        return top.plus(points.damperFoot().minus(top).unit().times(by));
    }
}
