package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.SubframeMount;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;

import java.util.List;

/**
 * A rear subframe's mount as it is made, each side, said as the right one: a round boss welded under the rail, its bolt
 * down through the subframe's sleeve to a washer and a nut. Its own frame is at the middle of that sleeve. Its points:
 * that, and where it meets the rail. The bush in the sleeve and the welds are not drawn.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record Boss(PickupFrame frame, SubframeMount is) {

    private static final int ROUND = 24;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    /** What is left between it and the sleeve; the washer and the nut under that. */
    private static final double GAP = 0.05;
    private static final double WASHER = 4.2;
    private static final double WASHER_THICK = 0.5;
    private static final double NUT = 1.4;
    private static final double NUT_DEEP = 1.4;

    /** It. */
    public Part part() {
        return new Part(is.name(), Group.FRAME, true, List.of(new Point("sleeve", new Vec3(0, 0, 0)),
                new Point(Clevis.RAIL, new Railed(frame, at()).side(is.along(), true))), form(),
                new Made(Material.STEEL, false)).as(new FrameParts.SubframeMount());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(is.out(), is.up(), is.along());
    }

    Mesh form() {
        final double thick = frame.thick().of(new FrameParts.SubframeMount());
        final double rail = new Seat(frame, is.round()).under(is.along()) - is.up();
        final double foot = is.sleeve() / 2 + GAP;
        final Shapes shapes = new Shapes(ROUND);
        return shapes.joined(List.of(
                new Sleeve(UP.times((rail + foot + thick) / 2), UP, rail - foot - thick, is.round(),
                        is.round() - thick, ROUND).mesh(),
                shapes.drum(UP.times(foot), UP.times(foot + thick), is.round()),
                shapes.drum(UP.times(-foot), UP.times(foot), is.bolt()),
                shapes.drum(UP.times(-foot - WASHER_THICK), UP.times(-foot), WASHER),
                new Shapes(6).drum(UP.times(-foot - WASHER_THICK - NUT_DEEP), UP.times(-foot - WASHER_THICK), NUT)));
    }
}
