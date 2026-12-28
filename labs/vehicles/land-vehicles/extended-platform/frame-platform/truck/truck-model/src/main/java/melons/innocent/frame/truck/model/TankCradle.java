package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.model.Places;
import melons.innocent.frame.truck.spec.HungMounts;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Course;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Profiled;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a round tank beside a truck's rail lies in, one each side, said as the right one ({@link HungMounts.Cradle}): a
 * plate on the rail's web, two ribs from it down and round under the tank, a strip along them for that to lie on, and
 * at their end a lip a strap is drawn down to. Its own frame is over the front axle, down the frame's middle, on the
 * ground. Its points: where it is on the rail, the tank's lowest line over it, "tank", and its highest, "strap".
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record TankCradle(TruckFrame frame, HungMounts.Cradle is) {

    static final String RAIL = "rail";
    public static final String TANK = "tank";
    public static final String STRAP = "strap";
    /** How thick the strip is, and how far off the tank. */
    public static final double STRIP = 0.4;
    public static final double OFF = 0.1;
    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double GAP = 0.02;
    /** How deep the ribs are where they come in under the tank, and at their end; and how far down that begins. */
    private static final double DEEP = 6.5;
    private static final double SHALLOW = 2.5;
    private static final double UNDER = 215;
    private static final int STEPS = 24;
    /** How far the lip stands out from the tank, and how thick it is. */
    private static final double LIP = 2.8;
    private static final double LIP_THICK = 0.6;

    /** It. */
    public Part part() {
        final Vec3 middle = new Vec3(is.at().out(), is.at().up(), is.along());
        return new Part(is.name(), Group.FRAME, true, List.of(
                new Point(RAIL, new Vec3(web(), frame.middle(), is.along())),
                new Point(TANK, middle.minus(UP.times(is.round()))),
                new Point(STRAP, middle.plus(UP.times(is.round())))), new Shapes(STEPS).joined(meshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.FuelTankBracket());
    }

    /** Its plate, its ribs, the strip on them, the lip and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(STEPS);
        final double thick = thick();
        final List<Mesh> all = new ArrayList<>(List.of(shapes.box(new Vec3(web() + GAP + thick / 2,
                (is.top() + is.low()) / 2, is.along()), thick, is.top() - is.low(), is.wide())));
        for (final int end : List.of(1, -1)) {
            all.add(new Plate(rib(), List.of(), new Vec3(0, 0, is.along() + end * (is.wide() - thick) / 2), RIGHT, UP,
                    thick).mesh());
            all.add(new BoltHead().on(new Vec3(web() + GAP + thick, is.top() - 5 - 10 * (end + 1) / 2.0, is.along()),
                    RIGHT));
        }
        final double half = is.wide() / 2;
        final List<Spot> section = List.of(new Spot(-half, -STRIP / 2), new Spot(half, -STRIP / 2),
                new Spot(half, STRIP / 2), new Spot(-half, STRIP / 2));
        final List<Vec3> round = round(is.arc().from(), is.arc().to(), OFF + STRIP / 2, OFF + STRIP / 2).stream()
                .map(s -> new Vec3(s.u(), s.v(), is.along())).toList();
        all.add(new Profiled(new Course(round, 1), round.stream().map(p -> section).toList(), AHEAD).mesh());
        all.add(lip(half));
        return all;
    }

    /** What the strap is drawn down to, out from the strip's end. */
    private Mesh lip(final double half) {
        final double angle = Math.toRadians(is.arc().to());
        final Vec3 out = new Vec3(Math.cos(angle), Math.sin(angle), 0);
        final Vec3 at = new Vec3(is.at().out(), is.at().up(), is.along()).plus(out.times(is.round() + OFF));
        return new Plate(List.of(new Spot(-half, 0), new Spot(half, 0), new Spot(half, LIP), new Spot(-half, LIP)),
                List.of(), at, AHEAD, out, LIP_THICK).mesh();
    }

    /** A rib, seen from behind: down by the rail, round under the tank, and back along that. */
    private List<Spot> rib() {
        final double near = web() + GAP + thick() / 2;
        final double inside = OFF + STRIP / 2;
        final List<Spot> all = new ArrayList<>(List.of(new Spot(near, is.top()), new Spot(near, is.low())));
        all.addAll(round(UNDER, is.arc().to(), inside + DEEP, inside + SHALLOW));
        all.addAll(round(is.arc().to(), is.arc().from(), inside, inside));
        all.add(new Spot(near + 2 * thick() + DEEP / 2, is.top()));
        return all;
    }

    /** Places round the tank from one angle to another, so far off it at the first and so far at the last. */
    private List<Spot> round(final double from, final double to, final double first, final double last) {
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k <= STEPS; k++) {
            final double share = (double) k / STEPS;
            final double angle = Math.toRadians(from + (to - from) * share);
            final double reach = is.round() + first + (last - first) * share;
            all.add(new Spot(is.at().out() + reach * Math.cos(angle), is.at().up() + reach * Math.sin(angle)));
        }
        return all;
    }

    private double thick() {
        return frame.thick().of(new FrameParts.FuelTankBracket());
    }

    /** How far out the rail's web's outer side is, at most, along it. */
    private double web() {
        return frame.across().at(is.along() + is.wide() / 2).far();
    }
}
