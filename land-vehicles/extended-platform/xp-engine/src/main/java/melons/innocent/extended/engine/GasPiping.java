package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What takes burnt gas, cooled, from its cooler over to the air it is breathed with: a tube to the first of its pipes,
 * that across the engine's front on legs bolted to the head; a pipe narrow at its middle; a hose, a clamp at either end
 * of it; and a last pipe along the engine and into the inlet manifold.
 *
 * @param pipe   how far round its pipes are inside, and how thick their wall is
 * @param bent   how round the last is bent
 * @param flange how the first two are bolted together, and the last on
 * @param legs   what the first stands on
 * @param throat how far round the second is at its narrowest
 * @param tube   what is round the end of the cooler and the first: how long, and how thick
 * @param hose   the same of the hose
 * @param clamp  a clamp: how wide, and how thick
 * @param round  how many flat sides it is round in
 * @param cast   what the first two pipes are made of
 * @param drawn  what the last is, the tube and the clamps
 * @param soft   what the hose is
 */
public record GasPiping(Spot pipe, double bent, EaredFlange flange, Legs legs, double throat, Spot tube, Spot hose,
                        Spot clamp, int round, Made cast, Made drawn, Made soft) {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double CLEAR = 0.03;

    /**
     * What the first pipe stands on: two webs, each out from a flat foot.
     *
     * @param apart how far either side of the middle they are
     * @param foot  how far across from a web its foot goes, and how far up and down
     * @param thick how thick they are
     */
    public record Legs(double apart, Spot foot, double thick) {
    }

    private double outer() {
        return pipe.u() + pipe.v();
    }

    /**
     * The first, from {@code from} straight to {@code to}, its feet about {@code head}, their faces square to
     * {@code ahead}. Its points: its two ends, "from" and "to", and "head".
     */
    public Part crossover(final String name, final Vec3 from, final Vec3 to, final Vec3 head, final Vec3 ahead) {
        final Vec3 way = to.minus(from).unit();
        final List<Mesh> forms = new ArrayList<>(List.of(straight(from, to), flange.mesh(to, way.times(-1), UP,
                outer())));
        final Vec3 off = from.minus(head);
        final Spot line = new Spot(off.dot(ahead), off.dot(UP));
        final Spot foot = legs.foot();
        for (final int side : List.of(1, -1)) {
            final Vec3 at = head.plus(way.times(side * legs.apart()));
            forms.add(new Plate(List.of(new Spot(-foot.u(), -foot.v()), new Spot(foot.u(), -foot.v()),
                    new Spot(foot.u(), foot.v()), new Spot(-foot.u(), foot.v())), List.of(),
                    at.plus(ahead.times(legs.thick() / 2)), way, UP, legs.thick()).mesh());
            forms.add(new Plate(web(line), List.of(), at, ahead, UP, legs.thick()).mesh());
        }
        return part(name, List.of(new Point("from", from), new Point("to", to), new Point("head", head)), forms, cast)
                .as(new AirAndFuel.GasCrossover());
    }

    /** A leg's web, from its foot to the near side of the pipe at {@code line}, ahead of the foot and over it. */
    private List<Spot> web(final Spot line) {
        final List<Spot> all = new ArrayList<>(List.of(new Spot(legs.thick(), legs.foot().v()),
                new Spot(legs.thick(), -legs.foot().v())));
        final double back = Math.atan2(-line.v(), -line.u());
        for (int k = -6; k <= 6; k++) {
            final double turn = back - k * Math.PI / 14;
            all.add(new Spot(line.u() + (outer() - pipe.v() / 2) * Math.cos(turn),
                    line.v() + (outer() - pipe.v() / 2) * Math.sin(turn)));
        }
        return all;
    }

    /** The second, narrow at its middle, bolted at {@code from}. Its points: its two ends, "from" and "to". */
    public Part venturi(final String name, final Vec3 from, final Vec3 to) {
        final double length = to.minus(from).length();
        final Vec3 way = to.minus(from).unit();
        final List<Spot> outline = new ArrayList<>();
        final List<Spot> along = List.of(new Spot(0, pipe.u()), new Spot(0.12, pipe.u()), new Spot(0.36, throat),
                new Spot(0.46, throat), new Spot(0.78, pipe.u()), new Spot(1, pipe.u()));
        along.forEach(s -> outline.add(new Spot(s.u() * length, s.v() + pipe.v())));
        along.reversed().forEach(s -> outline.add(new Spot(s.u() * length, s.v())));
        return part(name, List.of(new Point("from", from), new Point("to", to)), List.of(new Lathed(from, way, outline,
                round).mesh(), flange.mesh(from, way, UP, outer())), cast).as(new AirAndFuel.GasVenturi());
    }

    /** The last, by {@code corners}, bolted at its end. Its points: its two ends, "from" and "to". */
    public Part mixer(final String name, final List<Vec3> corners) {
        final Vec3 back = corners.get(corners.size() - 2).minus(corners.getLast()).unit();
        return part(name, List.of(new Point("from", corners.getFirst()), new Point("to", corners.getLast())),
                List.of(new BentPipe(new Bends(corners, bent).course(), outer(), pipe.v(), round).mesh(),
                        flange.mesh(corners.getLast(), back, new Vec3(0, 0, 1), outer())), drawn)
                .as(new AirAndFuel.GasMixerPipe());
    }

    /** What is round two ends that meet about {@code at}. Its point: that, "on". */
    public Part tube(final String name, final Vec3 at, final Vec3 way) {
        return part(name, List.of(new Point("on", at)), List.of(round(at, way, tube.u(), 0, tube.v())), drawn)
                .as(new AirAndFuel.ConnectingTube());
    }

    /** The hose, round two ends about {@code at}. Its points: "on", and where its clamps go, "clamp 1" and "clamp 2".
     */
    public Part hose(final String name, final Vec3 at, final Vec3 way) {
        final Vec3 off = way.times(hose.u() / 2 - clamp.u());
        return part(name, List.of(new Point("on", at), new Point("clamp 1", at.minus(off)), new Point("clamp 2",
                at.plus(off))), List.of(round(at, way, hose.u(), 0, hose.v())), soft)
                .as(new AirAndFuel.ConnectingHose());
    }

    /** A clamp round the hose at {@code at}, its screw on top. Its point: "on". */
    public Part clamp(final String name, final Vec3 at, final Vec3 way) {
        final double over = outer() + hose.v() + clamp.v() + 3 * CLEAR;
        final Vec3 across = way.cross(UP).times(clamp.u());
        final Vec3 screw = at.plus(UP.times(over + clamp.u() * 0.3));
        return part(name, List.of(new Point("on", at)), List.of(round(at, way, clamp.u(), hose.v() + CLEAR, clamp.v()),
                new Shapes(round).drum(screw.minus(across), screw.plus(across), clamp.u() * 0.35)), drawn)
                .as(new AirAndFuel.HoseClamp());
    }

    private Mesh straight(final Vec3 from, final Vec3 to) {
        return new Sleeve(from.plus(to).times(0.5), to.minus(from).unit(), to.minus(from).length(), outer(), pipe.u(),
                round).mesh();
    }

    /** A ring {@code thick} thick, {@code over} what is on the pipes. */
    private Mesh round(final Vec3 at, final Vec3 way, final double wide, final double over, final double thick) {
        final double inner = outer() + CLEAR + over;
        return new Sleeve(at, way, wide, inner + thick, inner, round).mesh();
    }

    private Part part(final String name, final List<Point> points, final List<Mesh> forms, final Made made) {
        return new Part(name, Group.ENGINE, false, points, new Shapes(round).joined(forms), made);
    }
}
