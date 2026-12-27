package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.powertrain.existences.EngineParts;

import java.util.ArrayList;
import java.util.List;

/**
 * A pushrod engine's inlet manifold, moulded in plastic, between its banks: a flange on each head round its inlet
 * ports, a runner from each port up to one long box over the valley that shares the air out, and at the front the
 * throttle, a round bore of 80 mm, as published, angled up. How high the box is, how long and how wide are estimates,
 * as is how far the throttle is angled. Its points: each bank's first port, where it is bolted.
 *
 * @param head how the heads are laid out
 */
record InletManifold(PushrodHead head) {
    private static final int ROUND = 20;
    /** How far over the crank the box's middle is; how wide it is and high; how far short of the heads' ends. */
    private static final double UP = 38.5;
    private static final double WIDE = 17;
    private static final double HIGH = 8;
    private static final double SHORT = 3;
    /** How far round the throttle is, how long, and how steeply it is angled up, in degrees. */
    private static final double THROTTLE = 4;
    private static final double LONG = 9;
    private static final double ANGLED = 20;

    /** It. */
    Part part() {
        final EngineFigures figures = head.figures();
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>();
        final List<Point> points = new ArrayList<>();
        final double from = head.front(0) + SHORT;
        final double to = head.rear(1) - SHORT;
        made.add(shapes.box(new Vec3(0, UP, (from + to) / 2), WIDE, HIGH, to - from));
        for (int b = 0; b < figures.banks(); b++) {
            points.add(new Point("bank " + (b + 1), head.at(b, 0, head.out(b, true))));
            final Vec3 off = head.way(b, new Vec3(1, 0, 0));
            for (int k = 0; k < figures.perBank(); k++) {
                final Vec3 port = head.at(b, k, head.out(b, true)).plus(off.times(HeadFigures.WALL / 2 + 0.05));
                final Vec3 out = port.plus(off.times(3));
                final double side = Math.signum(port.x());
                final Vec3 in = new Vec3(side * WIDE * 0.3, UP - HIGH * 0.4, port.z());
                final Vec3 under = new Vec3(side * WIDE * 0.33, UP - HIGH / 2 - 1.2, port.z());
                made.add(shapes.drum(port, port.plus(off.times(0.8)), head.port(true) + 0.9));
                made.add(shapes.pipe(List.of(port, out, under, in), head.port(true) + 0.3));
            }
        }
        final double a = Math.toRadians(ANGLED);
        final Vec3 throat = new Vec3(0, UP, from + 0.5);
        made.add(shapes.drum(throat, throat.plus(new Vec3(0, Math.sin(a), -Math.cos(a)).times(LONG)),
                THROTTLE + 0.5));
        return new Part(figures.name() + " inlet manifold", Group.ENGINE, false, points, shapes.joined(made),
                new Made(Material.PLASTIC, true)).as(new EngineParts.InletManifold());
    }
}
