package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A diesel's head, one casting over all its cylinders: a floor over the fire, holed for its valves' seats, its
 * injectors, its bolts and its water; a roof its springs stand on; two sides and two ends round the water between; and
 * through that its ports ({@link HeadPorts}), the wells its bolts stand in, and what its injectors and its valves'
 * guides go down. Its points: its face; each
 * cylinder's injector and where that's fuel and its ports come out at the sides; each valve's seat and its spring's;
 * each bolt's; and the top of its roof.
 *
 * @param plan where all is in it
 */
record DieselHead(HeadPlan plan) {

    private static final int ROUND = 24;
    private static final int SMALL = 14;

    /** It. */
    Part part() {
        final HeadCasting cast = plan.top().head();
        final List<Mesh> made = new ArrayList<>(new HeadPorts(plan).meshes());
        made.add(level(0, cast.fire(), floorHoles()));
        made.add(level(cast.high() - cast.roof(), cast.high(), roofHoles()));
        made.addAll(walls());
        for (final Vec3 bolt : plan.bolts()) {
            made.add(well(bolt));
        }
        final double under = cast.high() - cast.roof();
        for (int k = 0; k < plan.figures().cylinders().count(); k++) {
            made.addAll(new InjectorWell(plan, k).meshes());
            for (final boolean in : List.of(true, false)) {
                for (final int end : List.of(1, -1)) {
                    made.add(tube(plan.seat(in, k, end), new Spot(cast.guide().u(), under), cast.guide().v(),
                            plan.top().valves().guide().outer()));
                }
            }
        }
        return new Part(plan.figures().name() + " cylinder head", Group.ENGINE, false, points(),
                new Shapes(ROUND).joined(made), cast.made()).as(new EngineParts.CylinderHeadForDiesel());
    }

    private List<Point> points() {
        final double high = plan.top().head().high();
        final double middle = plan.figures().length() / 2;
        final List<Point> points = new ArrayList<>(List.of(
                new Point("face", new Vec3(0, plan.figures().face(), middle)),
                new Point("rear", new Vec3(0, plan.figures().face(), 0)),
                new Point("front", new Vec3(0, plan.figures().face() + high / 2, plan.figures().length())),
                new Point("top", new Vec3(0, plan.figures().face() + high, middle))));
        for (int k = 0; k < plan.figures().cylinders().count(); k++) {
            points.addAll(new InjectorWell(plan, k).points());
            points.add(new HeadPorts(plan).outside(true, k));
            points.add(new HeadPorts(plan).outside(false, k));
            points.add(new Point("water " + (k + 1), new Vec3(plan.top().head().half(), plan.figures().face()
                    + plan.top().head().water(), plan.figures().along(k))));
        }
        for (final boolean in : List.of(true, false)) {
            for (int k = 0; k < plan.figures().cylinders().count(); k++) {
                for (final int end : List.of(1, -1)) {
                    final Vec3 seat = plan.seat(in, k, end);
                    final String valve = plan.called(in, "valve", k) + (end > 0 ? ", front" : ", rear");
                    points.add(new Point(valve, seat));
                    points.add(new Point(valve + ", spring", seat.plus(HeadPlan.UP.times(high))));
                }
            }
        }
        final List<Vec3> bolts = plan.bolts();
        for (int i = 0; i < bolts.size(); i++) {
            points.add(new Point("bolt " + (i + 1), bolts.get(i)));
        }
        return points;
    }

    private List<List<Spot>> floorHoles() {
        final HeadCasting cast = plan.top().head();
        final List<List<Spot>> holes = new ArrayList<>(water());
        plan.bolts().forEach(b -> holes.add(new Outlines(SMALL).circle(new Spot(b.x(), b.z()), cast.bolts().hole())));
        for (int k = 0; k < plan.figures().cylinders().count(); k++) {
            holes.add(new Outlines(SMALL).circle(new Spot(0, plan.figures().along(k)), cast.injector().nozzle()));
            for (final boolean in : List.of(true, false)) {
                for (final int end : List.of(1, -1)) {
                    final Vec3 at = plan.seat(in, k, end);
                    holes.add(new Outlines(ROUND).circle(new Spot(at.x(), at.z()),
                            plan.top().row(in).seat().outer()));
                }
            }
        }
        return holes;
    }

    /** Where its water comes up from its block, seen from over it. */
    List<List<Spot>> water() {
        final Casting.Water water = plan.figures().casting().water();
        final List<List<Spot>> holes = new ArrayList<>();
        for (int j = 1; j < plan.figures().cylinders().count(); j++) {
            for (final int side : List.of(1, -1)) {
                holes.add(new Outlines(12).circle(new Spot(side * water.out(), plan.figures().main(j)), water.hole()));
            }
        }
        return holes;
    }

    private List<List<Spot>> roofHoles() {
        final HeadCasting cast = plan.top().head();
        final List<List<Spot>> holes = new ArrayList<>();
        plan.bolts().forEach(b -> holes.add(new Outlines(SMALL).circle(new Spot(b.x(), b.z()), cast.bolts().well())));
        for (int k = 0; k < plan.figures().cylinders().count(); k++) {
            holes.add(new Outlines(ROUND).circle(new Spot(0, plan.figures().along(k)), cast.injector().bore()));
            for (final boolean in : List.of(true, false)) {
                for (final int end : List.of(1, -1)) {
                    final Vec3 at = plan.seat(in, k, end);
                    holes.add(new Outlines(ROUND).circle(new Spot(at.x(), at.z()),
                            plan.top().valves().guide().outer()));
                }
            }
        }
        return holes;
    }

    /** A floor all over it, from {@code from} up to {@code to}. */
    private Mesh level(final double from, final double to, final List<List<Spot>> holes) {
        final double half = plan.top().head().half();
        final double end = plan.figures().length();
        return new Plate(List.of(new Spot(-half, 0), new Spot(half, 0), new Spot(half, end), new Spot(-half, end)),
                holes, new Vec3(0, plan.figures().face() + (from + to) / 2, 0), new Vec3(1, 0, 0), HeadPlan.ALONG,
                to - from).mesh();
    }

    /** Its two sides, its ports out through them, and its two ends between those. */
    private List<Mesh> walls() {
        final HeadCasting cast = plan.top().head();
        final double low = cast.fire();
        final double high = cast.high() - cast.roof();
        final double end = plan.figures().length();
        final double thick = cast.walls().u();
        final double in = cast.half() - thick;
        final List<Mesh> made = new ArrayList<>();
        for (final boolean inlet : List.of(true, false)) {
            made.add(new Plate(List.of(new Spot(0, low), new Spot(end, low), new Spot(end, high), new Spot(0, high)),
                    new HeadPorts(plan).openings(inlet), plan.at(inlet, new Spot(cast.half() - thick / 2, 0), 0),
                    HeadPlan.ALONG, HeadPlan.UP, thick).mesh());
        }
        final double close = cast.walls().v();
        for (final double z : List.of(close / 2, end - close / 2)) {
            made.add(new Plate(List.of(new Spot(-in, low), new Spot(in, low), new Spot(in, high), new Spot(-in, high)),
                    List.of(), new Vec3(0, plan.figures().face(), z), new Vec3(1, 0, 0), HeadPlan.UP, close).mesh());
        }
        return made;
    }

    /** What is cast round the bolt whose head sits at {@code seat}: a tube, and wider over that a well. */
    private Mesh well(final Vec3 seat) {
        final HeadCasting cast = plan.top().head();
        final HeadCasting.Wells w = cast.bolts();
        final double under = cast.high() - cast.roof();
        final double wide = w.well() + w.wall();
        return new Lathed(new Vec3(seat.x(), plan.figures().face(), seat.z()), HeadPlan.UP, List.of(
                new Spot(cast.fire(), w.hole()), new Spot(cast.fire(), w.boss()),
                new Spot(w.seat() - w.floor(), w.boss()), new Spot(w.seat() - w.floor(), wide), new Spot(under, wide),
                new Spot(under, w.well()), new Spot(w.seat(), w.well()), new Spot(w.seat(), w.hole())), SMALL).mesh();
    }

    /** A tube up through its water at {@code at}, its heights {@code from} the head's face. */
    private Mesh tube(final Vec3 at, final Spot from, final double outer, final double inner) {
        return new Sleeve(new Vec3(at.x(), plan.figures().face() + (from.u() + from.v()) / 2, at.z()), HeadPlan.UP,
                from.v() - from.u(), outer, inner, ROUND).mesh();
    }
}
