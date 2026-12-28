package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.axles.Held;
import melons.innocent.frame.axles.Shackled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What holds a leaf spring and swings it, on the right: the two bolts bent to a U over it and down round the axle's
 * tube to a plate under that, their nuts under the plate; and the shackle, two plates with a bush between them where it
 * hangs from the frame and the spring's rear eye between them below.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record LeafHardware(LeafPoints points, Shapes shapes) {

    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    private static final double GAP = 0.05;

    private Held held() {
        return points.axle().held();
    }

    /** The two U-bolts and their plate. */
    Part bolts() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("pad", points.seat());
        final LeafSpring spring = points.spring();
        final double leg = spring.wide() / 2 + held().wire() + GAP;
        final double top = spring.deep() + spring.thick() / 2 + held().wire() + GAP;
        final double under = -points.axle().housing().perch() - points.axle().housing().tube() - GAP;
        final List<Mesh> made = new ArrayList<>();
        made.add(shapes.box(at(0, under - held().plate() / 2, 0), 2 * leg + 3, held().plate(), 2 * held().apart() + 3));
        for (final int along : List.of(1, -1)) {
            final double z = along * held().apart();
            made.add(shapes.pipe(List.of(at(-leg, under, z), at(-leg, top, z), at(leg, top, z), at(leg, under, z)),
                    held().wire()));
            for (final int side : List.of(1, -1)) {
                made.add(new Shapes(6).drum(at(side * leg, under - held().plate() - 1.2, z),
                        at(side * leg, under - held().plate(), z), held().nut()));
            }
        }
        return MADE.part("rear spring U-bolts", Group.SPRINGS, true, named, shapes.joined(made))
                .as(new AxleParts.SpringClamps());
    }

    /** The shackle. */
    Part shackle() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final Vec3 pivot = points.pivot();
        final Vec3 eye = points.rearEye();
        named.put("pivot", pivot);
        named.put("eye", eye);
        return MADE.part("rear spring shackle", Group.LINKS, true, named,
                new Shackled(pivot, eye, points.spring().wide() / 2, held(), shapes).mesh())
                .as(new AxleParts.SpringShackle());
    }

    /** A place {@code x} out from the spring's middle, {@code up} over where it stands and {@code along} ahead. */
    private Vec3 at(final double x, final double up, final double along) {
        return points.seat().plus(new Vec3(x, up, along));
    }
}
