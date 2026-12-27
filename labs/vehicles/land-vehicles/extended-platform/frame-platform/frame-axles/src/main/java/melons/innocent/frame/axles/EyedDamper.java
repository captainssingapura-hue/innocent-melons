package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A damper with an eye at each end, its bolts across or along: its body on a neck over the lower eye, its rod out of
 * the top of that to the upper one, and a sleeve over both hung from the rod's top. Its body and its sleeve are as long
 * as they are, however far it is drawn out.
 *
 * @param foot   its lower eye
 * @param top    its upper one
 * @param size   how big it is
 * @param low    the way the bolt through its foot runs
 * @param high   the way the one through its top does
 * @param shapes what it is shaped with
 */
public record EyedDamper(Vec3 foot, Vec3 top, DamperSize size, Vec3 low, Vec3 high, Shapes shapes) {

    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    /** How much further round its sleeve is than its body, and how much of its body's its neck is. */
    private static final double OVER = 0.4;
    private static final double NECK = 1.5;
    /** From its lower eye, where its body begins; from its upper one, where its sleeve does, and how much it lacks. */
    private static final double FROM = 3.6;
    private static final double SLEEVE_FROM = 4;
    private static final double SLEEVE_SHORT = 9;

    public EyedDamper {
        if (top.minus(foot).length() < size.shut()) {
            throw new IllegalArgumentException("pushed in further than it goes: " + top.minus(foot).length());
        }
    }

    /** One with its bolts across. */
    public EyedDamper(final Vec3 foot, final Vec3 top, final DamperSize size, final Shapes shapes) {
        this(foot, top, size, new Vec3(1, 0, 0), new Vec3(1, 0, 0), shapes);
    }

    /** It, called {@code name}. */
    public Part part(final String name) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", foot);
        named.put("top", top);
        final Vec3 way = top.minus(foot).unit();
        final double to = size.shut() - SLEEVE_FROM;
        final double sleeve = size.shut() - SLEEVE_SHORT;
        final double over = size.body() + OVER;
        return MADE.part(name, Group.DAMPERS, true, named, shapes.joined(List.of(eye(foot, low), eye(top, high),
                shapes.drum(foot.plus(way.times(size.eye() - 0.3)), foot.plus(way.times(FROM)), size.body() / NECK),
                shapes.drum(foot.plus(way.times(FROM - 0.1)), foot.plus(way.times(to)), size.body()),
                shapes.drum(foot.plus(way.times(to - 0.5)), top.minus(way.times(size.eye() - 0.3)), size.rod()),
                shapes.drum(top.minus(way.times(SLEEVE_FROM)), top.minus(way.times(SLEEVE_FROM - 0.4)), over),
                new Sleeve(top.minus(way.times((SLEEVE_FROM + sleeve) / 2)), way, sleeve - SLEEVE_FROM, over,
                        size.body() + 0.1, 24).mesh()))).as(new AxleParts.Damper());
    }

    private Mesh eye(final Vec3 at, final Vec3 axis) {
        return new Sleeve(at, axis, size.wide(), size.eye(), size.bolt(), 24).mesh();
    }
}
