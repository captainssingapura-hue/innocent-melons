package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.StudBracket;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * A plate bolted to a truck's rail with a stud out of it as it is made ({@link StudBracket}). Its own frame is at the
 * middle of the eye on its stud. Its points: that, and where it meets the rail's web.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record RailStud(TruckFrame frame, StudBracket is) {

    /** The points it carries by and is held by. */
    public static final String STUD = "stud";
    static final String RAIL = "rail";
    private static final int ROUND = 24;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final double GAP = 0.02;
    /** Its plate, how high and how long; how far in from its corners its bolts are; and its boss. */
    private static final double HIGH = 16;
    private static final double LONG = 15;
    private static final double EDGE = 2.6;
    private static final double BOSS = 3;
    /** How deep the nut on its stud is. */
    private static final double NUT = 1.5;

    /** It. */
    public Part part() {
        return new Part(is.name(), Group.FRAME, true, List.of(new Point(STUD, new Vec3(0, 0, 0)), new Point(RAIL,
                new Vec3(rail(), 0, 0))), new Shapes(ROUND).joined(meshes()), new Made(Material.STEEL, false))
                .as(new FrameParts.DamperBracket());
    }

    /** It, its stud, the nut on that and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(ROUND);
        final double thick = frame.thick().of(new FrameParts.DamperBracket());
        final double face = rail() + GAP + thick;
        final double end = is.eye() / 2;
        final List<Mesh> all = new ArrayList<>(List.of(
                shapes.box(OUT.times(face - thick / 2), thick, HIGH, LONG),
                shapes.drum(OUT.times(face - thick / 2), OUT.times(-end), BOSS),
                shapes.drum(OUT.times(-end - 0.5), OUT.times(end + NUT), is.stud()),
                new Shapes(6).drum(OUT.times(end), OUT.times(end + NUT - 0.2), 2 * is.stud())));
        for (final int up : List.of(1, -1)) {
            for (final int ahead : List.of(1, -1)) {
                all.add(new BoltHead().on(new Vec3(face, up * (HIGH / 2 - EDGE), ahead * (LONG / 2 - EDGE)), OUT));
            }
        }
        return all;
    }

    /** How far out the rail's web is from the eye's middle: less than nought. */
    private double rail() {
        return frame.across().at(is.along()).far() - is.out();
    }
}
