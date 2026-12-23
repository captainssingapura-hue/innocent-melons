package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A damper with an eye at each end, its bolts across: its body on a neck over the lower eye, its rod out of the top of
 * that to the upper one, and a sleeve over both hung from the rod's top. Its body and its sleeve are as long as they
 * are, however far it is drawn out.
 *
 * @param foot   its lower eye
 * @param top    its upper one
 * @param shapes what it is shaped with
 */
record EyedDamper(Vec3 foot, Vec3 top, Shapes shapes) {

    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final double EYE = 1.9;
    private static final double EYE_LONG = 4.2;
    private static final double BOLT = 0.7;
    private static final double BODY = 2.4;
    private static final double OVER = 2.8;
    private static final double ROD = 0.9;
    private static final double NECK = 1.6;
    /** From its lower eye, where its body begins and ends; and from its upper one, its sleeve. */
    private static final double FROM = 3.6;
    private static final double TO = 28;
    private static final double SLEEVE_FROM = 4;
    private static final double SLEEVE_TO = 23;

    EyedDamper {
        if (top.minus(foot).length() < TO + SLEEVE_FROM) {
            throw new IllegalArgumentException("pushed in further than it goes: " + top.minus(foot).length());
        }
    }

    /** It, called {@code name}. */
    Part part(final String name) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", foot);
        named.put("top", top);
        final Vec3 way = top.minus(foot).unit();
        return MADE.part(name, Group.DAMPERS, true, named, shapes.joined(List.of(eye(foot), eye(top),
                shapes.drum(foot.plus(way.times(EYE - 0.3)), foot.plus(way.times(FROM)), NECK),
                shapes.drum(foot.plus(way.times(FROM - 0.1)), foot.plus(way.times(TO)), BODY),
                shapes.drum(foot.plus(way.times(TO - 0.5)), top.minus(way.times(EYE - 0.3)), ROD),
                shapes.drum(top.minus(way.times(SLEEVE_FROM)), top.minus(way.times(SLEEVE_FROM - 0.4)), OVER),
                new Sleeve(top.minus(way.times((SLEEVE_FROM + SLEEVE_TO) / 2)), way, SLEEVE_TO - SLEEVE_FROM, OVER,
                        BODY + 0.1, 24).mesh())));
    }

    private Mesh eye(final Vec3 at) {
        return new Sleeve(at, ACROSS, EYE_LONG, EYE, BOLT, 24).mesh();
    }
}
