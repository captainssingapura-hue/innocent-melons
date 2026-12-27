package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.MountParts;
import melons.innocent.bodyshop.spec.CabStance;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.extended.travel.Moved;
import melons.innocent.frame.axles.AirBag;
import melons.innocent.frame.axles.DamperSize;
import melons.innocent.frame.axles.EyedDamper;
import melons.innocent.frame.spec.CabMounts;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a cab is held by behind, said as the right one: an air spring on the frame's bracket and a damper beside it,
 * both as an axle has them but smaller, and the seat on the cab's back that both push on.
 *
 * @param frame  the truck's frame
 * @param stance how the cab stands on it
 * @param cell   the cab's safety cell
 */
record RearMount(TruckFrame frame, CabStance stance, SafetyCell cell) {

    /** The points its parts meet at. */
    static final String FOOT = "foot";
    static final String BELLOWS = "bellows";
    static final String TOP = "top";
    static final String SPRING = "spring";
    static final String DAMPER = "damper";
    static final String CAB = "cab";
    /** Its air spring and its damper. */
    static final AirBag AIR = new AirBag(7, 4.5, 4.4, 6.2);
    static final DamperSize DAMPS = new DamperSize(2.2, 0.8, 1.7, 3.6, 0.65, 26);
    private static final int ROUND = 24;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 BACK = new Vec3(0, 0, -1);
    private static final double GAP = 0.02;
    /** How far apart the bolts through its seat's plate are, how far round their heads and how deep. */
    private static final double APART = 4;
    private static final double HEAD = 0.9;
    private static final double DEEP = 0.7;

    /** The piston, on the frame's bracket. */
    Part piston() {
        return air("cab air spring piston", Material.PLASTIC, AIR.stood(base()), FOOT, base(), BELLOWS, top())
                .as(new AxleParts.AirSpringPiston());
    }

    /** The bellows, from that up to the seat. */
    Part bellows() {
        return air("cab air spring", Material.RUBBER, AIR.bellows(top(), new Moved(), shelf()), FOOT, top(), TOP,
                shelf()).as(new AxleParts.AirSpring());
    }

    /** The damper, upright. */
    Part damper() {
        final CabMounts.SpringArm on = frame.cab().rear();
        return new EyedDamper(new Vec3(on.out(), on.up(), on.ledge().along()), stud(), DAMPS, new Shapes(ROUND))
                .part("cab damper");
    }

    /** The seat, on the cell's back, as thick as that says. */
    Part seat() {
        final Place held = held();
        final Map<String, Vec3> points = new LinkedHashMap<>();
        points.put(SPRING, shelf());
        points.put(DAMPER, stud());
        points.put(CAB, new Vec3(held.across(), held.up(), held.along()));
        return new Making(new Made(Material.STEEL, false)).part("cab spring seat", Group.UNDERBODY, true, points,
                new Shapes(ROUND).joined(seat(cell.thick().of(new MountParts.SpringSeat()), held.up())))
                .as(new MountParts.SpringSeat());
    }

    /** Its plate, its shelf, its cheeks, its stud and its bolts' heads, each a closed form. */
    List<Mesh> seat(final double thick, final double bolts) {
        final CabStance.Seat is = stance.seat();
        final Shapes shapes = new Shapes(ROUND);
        final double middle = (is.in() + is.out()) / 2;
        final double wide = is.out() - is.in();
        final double face = GAP + thick;
        final Vec3 back = new Vec3(0, 0, held().along());
        final List<Mesh> all = new ArrayList<>(List.of(
                shapes.box(back.plus(new Vec3(middle, (is.low() + is.top()) / 2, -face + thick / 2)), wide,
                        is.top() - is.low(), thick),
                shapes.box(back.plus(new Vec3(middle, is.low() + thick / 2, -(face + is.behind()) / 2)),
                        wide - 2 * thick, thick, is.behind() - face)));
        final double up = is.top() - is.low();
        for (final double out : new double[] {is.in() + thick / 2, is.out() - thick / 2}) {
            all.add(new Plate(List.of(new Spot(face, 0), new Spot(is.behind(), 0), new Spot(is.behind(), is.end()),
                    new Spot(face, up)), List.of(), back.plus(new Vec3(out, is.low(), 0)), BACK, UP, thick).mesh());
        }
        for (int k = -1; k <= 1; k++) {
            final Vec3 at = back.plus(new Vec3(middle + k * APART, bolts, -face));
            all.add(new Shapes(6).drum(at.plus(new Vec3(0, 0, 0.05)), at.plus(BACK.times(DEEP)), HEAD));
        }
        final CabMounts.SpringArm on = frame.cab().rear();
        final int way = on.ledge().way();
        final Vec3 side = OUT.times(way);
        final double end = on.ledge().in() ? is.in() : is.out();
        final double near = on.out() - way * on.eye() / 2;
        final double far = on.out() + way * on.eye() / 2;
        final Vec3 line = new Vec3(0, stud().y(), stud().z());
        all.add(shapes.drum(line.plus(OUT.times(end - way * 0.05)), line.plus(OUT.times(near)), 2 * on.stud()));
        all.add(shapes.drum(line.plus(OUT.times(near - way * 0.05)), line.plus(OUT.times(far)).plus(side.times(1.2)),
                on.stud()));
        all.add(new Shapes(6).drum(line.plus(OUT.times(far)), line.plus(OUT.times(far + way)), 2 * on.stud()));
        return all;
    }

    /** How hard its air is pressed, in bar, carrying {@code newtons}. */
    double pressure(final double newtons) {
        return AIR.pressure(newtons);
    }

    private Vec3 base() {
        final CabMounts.SpringArm on = frame.cab().rear();
        final double along = on.ledge().along();
        return new Vec3(on.ledge().in() ? frame.inside(along) - on.ledge().bolt()
                : frame.across().at(along).far() + on.ledge().bolt(), on.ledge().top(), along);
    }

    /** Where the cab is bolted to its seat, in the truck's frame. */
    private Place held() {
        return stance.of(cell.held().getLast().at());
    }

    private Vec3 top() {
        return base().plus(UP.times(AIR.piston()));
    }

    /** The underside of the seat, over the spring. */
    private Vec3 shelf() {
        return new Vec3(base().x(), stance.seat().low(), base().z());
    }

    /** The middle of the damper's upper eye. */
    private Vec3 stud() {
        return new Vec3(frame.cab().rear().out(), stance.seat().low() + stance.seat().stud(), base().z());
    }

    private Part air(final String name, final Material of, final Mesh form, final String one, final Vec3 at,
                     final String other, final Vec3 there) {
        final Map<String, Vec3> points = new LinkedHashMap<>();
        points.put(one, at);
        points.put(other, there);
        return new Making(new Made(of, true)).part(name, Group.SPRINGS, true, points, form);
    }
}
