package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Duct;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.List;

/**
 * An engine in line's exhaust manifold, with a turbocharger on its middle: one pipe along the engine from either end,
 * each for half its cylinders, the two bent out side by side to one flange and not met before. In three pieces, so it
 * can grow as it gets hot: a middle one, and one slid into it at either end.
 *
 * @param runner what comes to it from each cylinder
 * @param out    how far from the head the middle of its pipes is
 * @param inside how far round its pipes are inside
 * @param wall   how thick their wall is
 * @param bent   how round they are bent
 * @param flange what the turbocharger is on
 * @param reach  how far from the head that is
 * @param slip   what an end is slid into: how long, how thick, and how far from the pipe in it
 * @param past   how far past the last cylinder an end goes
 * @param round  how many flat sides it is round in
 * @param made   what it is made of
 */
public record TurboManifold(PortRunner runner, double out, double inside, double wall, double bent,
                            SplitFlange flange, double reach, Slip slip, double past, int round, Made made) {

    /**
     * What an end is slid into.
     *
     * @param length how much of the end is in it
     * @param wall   how thick its wall is
     * @param clear  how far from the end that is
     */
    public record Slip(double length, double wall, double clear) {
    }

    /**
     * Its middle piece, on the head's ports {@code ports}, one for each cylinder there, {@code out} from them; its two
     * pipes from {@code front} and {@code rear}, where its ends begin. Its points: each port; and where the
     * turbocharger is.
     */
    public Part middle(final String name, final List<Vec3> ports, final Vec3 way, final double front,
                       final double rear) {
        final Vec3 half = ports.getFirst().plus(ports.getLast()).times(0.5);
        final List<Mesh> made = new ArrayList<>();
        ports.forEach(p -> made.addAll(runner.meshes(p, way, out - inside * 0.7)));
        final List<Vec3> on = List.of(new Vec3(0, 0, 1), new Vec3(0, 0, -1));
        for (int k = 0; k < on.size(); k++) {
            final Vec3 from = new Vec3(half.x(), half.y(), k == 0 ? front : rear).plus(way.times(out));
            final double off = flange.middle(flange.wides().size() - 1 - k);
            made.add(stream(from, half.plus(new Vec3(0, 0, off)), way, flange.opening(flange.wides().size() - 1 - k)));
            made.addAll(socket(from, on.get(k)));
        }
        final Vec3 at = half.plus(way.times(reach));
        made.add(flange.plate(at.minus(way.times(flange.thick() / 2)), new Vec3(0, 0, 1), new Vec3(0, 1, 0)));
        final List<Point> points = points(ports);
        points.add(new Point("turbocharger", at));
        return part(name, points, made);
    }

    /** One of its ends, on {@code ports}, slid into the middle piece at {@code joint}, closed past its last. */
    public Part end(final String name, final List<Vec3> ports, final Vec3 way, final double joint) {
        final Vec3 off = way.times(out);
        final Vec3 last = ports.getLast();
        final double on = Math.signum(last.z() - joint);
        final Vec3 from = new Vec3(last.x(), last.y(), joint + on * slip.clear()).plus(off);
        final Vec3 to = last.plus(off).plus(new Vec3(0, 0, on * past));
        final List<Mesh> made = new ArrayList<>();
        ports.forEach(p -> made.addAll(runner.meshes(p, way, out - inside * 0.7)));
        made.add(new BentPipe(new Course(List.of(from, to), 1), inside + wall, wall, round).mesh());
        made.add(new Shapes(round).drum(to, to.plus(new Vec3(0, 0, on * wall)), inside + wall));
        return part(name, points(ports), made);
    }

    private Part part(final String name, final List<Point> points, final List<Mesh> forms) {
        return new Part(name, Group.EXHAUST, false, points, new Shapes(round).joined(forms), made)
                .as(new ServiceParts.ExhaustManifoldForTurbocharger());
    }

    private List<Point> points(final List<Vec3> ports) {
        final List<Point> points = new ArrayList<>();
        for (int k = 0; k < ports.size(); k++) {
            points.add(new Point("port " + (k + 1), ports.get(k)));
        }
        return points;
    }

    /** From {@code from} along the engine to beside {@code port}, and there out to the flange, narrowing to its
     * opening. */
    private Mesh stream(final Vec3 from, final Vec3 port, final Vec3 way, final Section opening) {
        final Course course = new Bends(List.of(from, port.plus(way.times(out)),
                port.plus(way.times(reach - flange.thick()))), bent).course();
        final List<Vec3> points = course.points();
        final List<Vec3> ways = course.ways();
        final Vec3 up = new Vec3(0, 1, 0);
        final Section pipe = new Section(2 * inside);
        final List<Duct.Station> stations = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            final double share = Math.max(0, i - 1) / (points.size() - 2.0);
            stations.add(new Duct.Station(points.get(i), up.cross(ways.get(i)).unit(), up,
                    pipe.toward(opening, share), wall));
        }
        return new Duct(stations, round).mesh();
    }

    /** What an end is slid into, from {@code from} the way {@code on}, and what holds that to the pipe. */
    private List<Mesh> socket(final Vec3 from, final Vec3 on) {
        final double inner = inside + wall + slip.clear();
        final double held = slip.wall();
        return List.of(new Sleeve(from.plus(on.times(slip.length() / 2)), on, slip.length(), inner + slip.wall(),
                inner, round).mesh(), new Sleeve(from.minus(on.times(held / 2)), on, held, inner + slip.wall(),
                inside + wall, round).mesh());
    }
}
