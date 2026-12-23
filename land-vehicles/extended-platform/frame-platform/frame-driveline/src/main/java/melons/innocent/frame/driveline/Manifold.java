package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.pipes.Bends;
import melons.innocent.extended.pipes.BentPipe;
import melons.innocent.extended.rear.Flange;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.engine.ExhaustPorts;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One bank's exhaust manifold, between the V's two heads: a flange along the head, a short pipe out of each port, and
 * the pipe they all run into, back to its own flange behind the engine. The turbochargers, which would sit here, are
 * not made.
 *
 * @param engine the engine, where it is
 * @param bank   which bank's, from nought
 */
record Manifold(EngineInFrame engine, int bank) {

    private static final Making CAST = new Making(new Made(Material.STEEL, true));
    private static final int ROUND = 20;
    /** The flange on the head: how thick, how far past the ports along it and how high; how far off the head's side. */
    private static final double PLATE = 0.8;
    private static final double PAST = 2;
    private static final double HIGH = 3.4;
    private static final double GAP = 0.03;
    /** How far out of the ports the pipe they run into is; how far round that is; how thick any wall is. */
    private static final double OUT = 5;
    private static final double PIPE = 2.3;
    private static final double WALL = 0.25;
    private static final double BENT = 5;
    /** Its flange behind: how far out, how high over the rails' bottom, how far behind the front axle; how round. */
    private static final double BACK_OUT = 6.8;
    private static final double BACK_UP = 57.5;
    private static final double BACK = -35;
    private static final double FLANGE = 3.7;

    /** What it is called. */
    String called() {
        return "exhaust manifold, bank " + (bank + 1);
    }

    /** What the pipe down from it is bolted to. */
    Flange flange() {
        return new Flange(new Vec3(side() * BACK_OUT, engine.frame().ground() + BACK_UP, BACK),
                new Vec3(0, -0.35, -1).unit());
    }

    /** It. */
    Part part() {
        final List<ExhaustPorts.Port> ports = ports();
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>(List.of(plate(ports)));
        for (final ExhaustPorts.Port port : ports) {
            final Vec3 from = port.at().plus(port.out().times(PLATE + GAP));
            made.add(new BentPipe(new Course(List.of(from, port.at().plus(port.out().times(OUT - PIPE + 0.4))), 1),
                    round() + WALL, WALL, ROUND).mesh());
        }
        final Vec3 first = ports.getFirst().at().plus(ports.getFirst().out().times(OUT));
        final Vec3 last = ports.getLast().at().plus(ports.getLast().out().times(OUT));
        final Vec3 along = last.minus(first).unit();
        final Flange flange = flange();
        final Vec3 start = first.minus(along.times(2));
        made.add(new BentPipe(new Bends(List.of(start, last.plus(along.times(4)),
                flange.at().minus(flange.way().times(4)), flange.at()), BENT).course(), PIPE, WALL, ROUND).mesh());
        made.add(shapes.drum(start.minus(along.times(0.4)), start, PIPE));
        made.add(new Sleeve(flange.at().minus(flange.way().times(0.5)), flange.way(), 1, FLANGE, PIPE, ROUND).mesh());
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("head", engine.carrying().at(new ExhaustPorts(engine.engine()).first(bank)));
        named.put("pipe", flange.at());
        return CAST.part(called(), Group.EXHAUST, false, named, shapes.joined(made))
                .as(new ServiceParts.ExhaustManifold());
    }

    /** The flange on the head, holed for each port. */
    private Mesh plate(final List<ExhaustPorts.Port> ports) {
        final Vec3 first = ports.getFirst().at();
        final Vec3 way = ports.getLast().at().minus(first);
        final Vec3 u = way.unit();
        final Vec3 out = ports.getFirst().out();
        final Outlines outlines = new Outlines(ROUND);
        final List<List<Spot>> holes = ports.stream().map(p -> outlines.circle(new Spot(p.at().minus(first).dot(u), 0),
                round())).toList();
        final double length = way.length() + PAST;
        return new Plate(List.of(new Spot(-PAST, -HIGH / 2), new Spot(length, -HIGH / 2), new Spot(length, HIGH / 2),
                new Spot(-PAST, HIGH / 2)), holes, first.plus(out.times(PLATE / 2 + GAP)), u, out.cross(u), PLATE)
                .mesh();
    }

    private double round() {
        return new ExhaustPorts(engine.engine()).round();
    }

    private double side() {
        return Math.signum(ports().getFirst().at().x());
    }

    private List<ExhaustPorts.Port> ports() {
        return new ExhaustPorts(engine.engine()).of(bank).stream().map(p -> new ExhaustPorts.Port(
                engine.carrying().at(p.at()), engine.carrying().way(p.out()))).toList();
    }
}
