package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.HungMounts;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What the tank of the fluid a truck's exhaust is cleaned with stands on, on its left rail ({@link HungMounts.Tray}): a
 * plate down from the rail's web and a tray out from its foot, ribs under that. Its own frame is over the front axle,
 * down the frame's middle, on the ground. Its points: where it is on the rail, and the middle of its tray, "tank".
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record HungTray(TruckFrame frame, HungMounts.Tray is) {

    static final String RAIL = "rail";
    public static final String TANK = "tank";
    private static final int ROUND = 24;
    private static final Vec3 LEFT = new Vec3(-1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double GAP = 0.02;
    /** How deep its ribs are by the plate and at their ends; and how far its bolts are from its edges. */
    private static final double DEEP = 8;
    private static final double SHALLOW = 2;
    private static final double EDGE = 4;

    /** It. */
    public Part part() {
        final Vec3 rail = new Vec3(web(), frame.middle(), is.along());
        return new Part(is.name(), Group.FRAME, false, List.of(new Point(RAIL + ", right", rail),
                new Point(RAIL + ", left", new Vec3(-rail.x(), rail.y(), rail.z())),
                new Point(TANK, new Vec3(-(face() + is.out()) / 2, is.up(), is.along()))),
                new Shapes(ROUND).joined(meshes()), new Made(Material.STEEL, false))
                .as(new FrameParts.ExhaustFluidTankBracket());
    }

    /** How far out from the frame's middle its plate's outer face is. */
    public double face() {
        return web() + GAP + thick();
    }

    /** Its plate, its tray, the ribs and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(ROUND);
        final double thick = thick();
        final double low = is.up() - thick - DEEP;
        final List<Mesh> all = new ArrayList<>(List.of(
                shapes.box(new Vec3(thick / 2 - face(), (is.top() + low) / 2, is.along()), thick, is.top() - low,
                        is.length()),
                shapes.box(new Vec3(-(face() - thick / 2 + is.out()) / 2, is.up() - thick / 2, is.along()),
                        is.out() - face() + thick / 2, thick, is.length())));
        final double near = face() - thick / 2;
        for (final int end : List.of(1, -1)) {
            all.add(new Plate(List.of(new Spot(near, low), new Spot(near + DEEP, low), new Spot(is.out(),
                    is.up() - thick / 2 - SHALLOW), new Spot(is.out(), is.up() - thick / 2),
                    new Spot(near, is.up() - thick / 2)), List.of(), new Vec3(0, 0, is.along()
                    + end * (is.length() / 2 - EDGE)), LEFT, UP, thick).mesh());
            for (final double up : List.of(is.top() - EDGE, is.top() - 4 * EDGE)) {
                all.add(new BoltHead().on(new Vec3(-face(), up, is.along() + end * (is.length() / 2 - EDGE)), LEFT));
            }
        }
        return all;
    }

    private double thick() {
        return frame.thick().of(new FrameParts.ExhaustFluidTankBracket());
    }

    private double web() {
        return frame.across().at(is.along() + is.length() / 2).far();
    }
}
