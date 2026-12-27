package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.glm.engine.ExhaustPorts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One bank's exhaust manifold, on whichever side of its head the ports are, between the V's two or outside: a flange
 * along the head, a short pipe out of each port, and the pipe they all run into, back to its own flange behind the
 * engine. The turbochargers, which would sit between the light pickup's heads, are not made.
 *
 * @param engine the engine, where it is
 * @param bank   which bank's, from nought
 * @param size   how big it is
 */
record Manifold(EngineInFrame engine, int bank, ManifoldSize size) {

    private static final Making CAST = new Making(new Made(Material.STEEL, true));
    private static final int ROUND = 20;
    /** How far off the head's side its flange is drawn. */
    private static final double GAP = 0.03;

    /** What it is called. */
    String called() {
        return "exhaust manifold, bank " + (bank + 1);
    }

    /** What the pipe down from it is bolted to. */
    Flange flange() {
        return new Flange(new Vec3(side() * size.back().out(), engine.frame().ground() + size.back().up(),
                size.back().along()), size.back().way().unit());
    }

    /** It. */
    Part part() {
        final List<ExhaustPorts.Port> ports = ports();
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>(List.of(plate(ports)));
        for (final ExhaustPorts.Port port : ports) {
            final Vec3 from = port.at().plus(port.out().times(size.plate() + GAP));
            final Vec3 to = port.at().plus(port.out().times(size.out() - size.pipe() + 0.4));
            made.add(new BentPipe(new Course(List.of(from, to), 1), round() + size.wall(), size.wall(), ROUND).mesh());
        }
        final Vec3 first = ports.getFirst().at().plus(ports.getFirst().out().times(size.out()));
        final Vec3 last = ports.getLast().at().plus(ports.getLast().out().times(size.out()));
        final Vec3 along = last.minus(first).unit();
        final Flange flange = flange();
        final Vec3 start = first.minus(along.times(2));
        made.add(new BentPipe(new Bends(List.of(start, last.plus(along.times(4)),
                flange.at().minus(flange.way().times(4)), flange.at()), size.bent()).course(), size.pipe(),
                size.wall(), ROUND).mesh());
        made.add(shapes.drum(start.minus(along.times(0.4)), start, size.pipe()));
        made.add(new Sleeve(flange.at().minus(flange.way().times(0.5)), flange.way(), 1, size.back().round(),
                size.pipe(), ROUND).mesh());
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
        return new Plate(outline(first, u, out.cross(u), way.length() + size.past()), holes,
                first.plus(out.times(size.plate() / 2 + GAP)), u, out.cross(u), size.plate()).mesh();
    }

    /** Its outline from {@code first} along {@code u} and up {@code v}, cut away round each plug. */
    private List<Spot> outline(final Vec3 first, final Vec3 u, final Vec3 v, final double length) {
        final List<Spot> plugs = new ExhaustPorts(engine.engine()).plugs(bank).stream()
                .map(p -> engine.carrying().at(p).minus(first)).map(p -> new Spot(p.dot(u), p.dot(v)))
                .sorted(Comparator.comparingDouble(Spot::u).reversed()).toList();
        final double high = size.high() / 2;
        final boolean over = plugs.stream().allMatch(p -> p.v() > 0);
        final double side = over ? 1 : -1;
        final List<Spot> outline = new ArrayList<>(List.of(new Spot(-size.past(), -high * side),
                new Spot(length, -high * side), new Spot(length, high * side)));
        for (final Spot plug : plugs) {
            final double floor = plug.v() - side * size.clear();
            outline.addAll(List.of(new Spot(plug.u() + size.clear(), high * side),
                    new Spot(plug.u() + size.clear(), floor), new Spot(plug.u() - size.clear(), floor),
                    new Spot(plug.u() - size.clear(), high * side)));
        }
        outline.add(new Spot(-size.past(), high * side));
        return over ? outline : outline.reversed();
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
