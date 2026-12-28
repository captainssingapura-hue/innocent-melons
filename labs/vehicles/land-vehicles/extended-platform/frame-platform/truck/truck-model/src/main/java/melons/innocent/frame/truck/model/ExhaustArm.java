package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.ExhaustMounts;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * An arm out from a truck's right rail that the box its gas is cleaned in is bolted to, as it is made ({@link
 * ExhaustMounts.Arm}). Its own frame is over the front axle, down the frame's middle, on the ground. Its points: where
 * it is on the rail, and the middle of what is bolted to it, "box".
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record ExhaustArm(TruckFrame frame, ExhaustMounts.Arm is) {

    /** The points it is held by, on the right and as the other rail has it, and carries by. */
    static final String RAIL = "rail";
    public static final String BOX = "box";
    private static final int ROUND = 24;
    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double GAP = 0.02;
    /** How far from its edges its bolts are. */
    private static final double EDGE = 3;
    private static final int STEPS = 20;

    /** It. */
    public Part part() {
        final Vec3 rail = new Vec3(frame.across().at(is.along()).far(), frame.middle(), is.along());
        return new Part(is.name(), Group.FRAME, false, List.of(new Point(RAIL + ", right", rail),
                new Point(RAIL + ", left", new Vec3(-rail.x(), rail.y(), rail.z())),
                new Point(BOX, new Vec3(is.held().out(), is.held().up(), is.along()))),
                new Shapes(ROUND).joined(meshes()), new Made(Material.STEEL, false))
                .as(new FrameParts.ExhaustBracket());
    }

    /** It and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final double thick = frame.thick().of(new FrameParts.ExhaustBracket());
        final double low = is.top() - is.foot().down();
        final Vec3 from = web(is.along() - is.box() * thick);
        final Vec3 to = web(is.along() + is.box() * is.foot().length());
        final Vec3 way = to.minus(from).unit();
        final Vec3 off = new Vec3(Math.abs(way.z()), 0, -way.x() * Math.signum(way.z()));
        final double length = to.minus(from).length();
        final double gap = GAP + bulge(from, to);
        final Vec3 face = from.plus(off.times(gap + thick));
        final List<Mesh> all = new ArrayList<>(List.of(new Plate(List.of(new Spot(0, low), new Spot(length, low),
                new Spot(length, is.top()), new Spot(0, is.top())), List.of(), from.plus(off.times(gap + thick / 2)),
                way, UP, thick).mesh(), across(thick, low, from.x() + gap + thick / 2)));
        for (final double along : List.of(2 * EDGE, length - EDGE)) {
            for (final double up : List.of(low + EDGE, is.top() - EDGE)) {
                all.add(new BoltHead().on(face.plus(way.times(along)).plus(UP.times(up)), off));
            }
        }
        for (final int side : List.of(1, -1)) {
            all.add(new BoltHead().on(new Vec3(is.held().out() + side * is.held().out() / 4, is.top() - EDGE,
                    is.along() - is.box() * thick), new Vec3(0, 0, -is.box())));
        }
        return all;
    }

    /** What reaches out, narrowing to its tip, from {@code near} out. */
    private Mesh across(final double thick, final double low, final double near) {
        return new Plate(List.of(new Spot(near, low), new Spot(near + 6, low), new Spot(is.out(), is.top() - is.tip()),
                new Spot(is.out(), is.top()), new Spot(near, is.top())), List.of(), new Vec3(0, 0, is.along()
                - is.box() * thick / 2), RIGHT, UP, thick).mesh();
    }

    /** How far out over the straight line {@code from} one place {@code to} another the web curves between. */
    private double bulge(final Vec3 from, final Vec3 to) {
        double most = 0;
        for (int k = 1; k < STEPS; k++) {
            final Vec3 on = from.plus(to.minus(from).times((double) k / STEPS));
            most = Math.max(most, web(on.z()).x() - on.x());
        }
        return most;
    }

    /** The rail's web's outer side at {@code along}. */
    private Vec3 web(final double along) {
        return new Vec3(frame.across().at(along).far(), 0, along);
    }
}
