package melons.innocent.frame.trailer.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.SlideHanger;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One of the hangers a trailer's springs are held by, made: its cheeks, and across between them its bolts, their heads
 * outside, and the round shoe a spring's end slides under.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
record TrailerHanger(ContainerTrailerFrame frame, SlideHanger is) {

    /** How far each way of the main beam's middle its cheeks begin. */
    static final double IN = 5;
    private static final int ROUND = 32;
    private static final double HEAD = 1.7;
    private static final double HEAD_LONG = 0.9;

    /** It, what springs, rods and levers are joined to it at open, each called as it is in its figures. */
    TrailerPiece piece() {
        final double thick = frame.thick().of(new FrameParts.SpringHanger());
        final List<Spot> cheek = is.cheek().stream().map(c -> new Spot(c.along(), c.high())).toList();
        final List<Mesh> forms = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            final double in = frame.out() + side * IN;
            final double far = in + side * thick;
            forms.add(new Slabs().across(cheek, Math.min(in, far), Math.max(in, far)));
            is.across().stream().filter(a -> !a.name().equals(SlideHanger.CAM)).forEach(a -> forms.add(
                    new Shapes(6).drum(at(a, side * (IN + thick)), at(a, side * (IN + thick + HEAD_LONG)),
                            HEAD * a.round())));
        }
        final Map<String, Vec3> open = new LinkedHashMap<>();
        is.across().forEach(a -> {
            forms.add(new Shapes(ROUND).drum(at(a, -IN), at(a, IN), a.round()));
            open.put(a.name(), at(a, 0));
        });
        return new TrailerPiece(is.name(), new FrameParts.SpringHanger(), Group.FRAME, new Made(Material.STEEL, false),
                true, open, forms);
    }

    private Vec3 at(final SlideHanger.Across across, final double out) {
        return new Vec3(frame.out() + out, across.at().high(), across.at().along());
    }
}
