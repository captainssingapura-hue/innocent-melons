package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Platform;
import melons.innocent.glm.core.Point;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * The top of a truck's diesel, put together: its gasket, its head and the bolts that hold it down; on that the housing
 * its two camshafts turn in, its caps, and on them the two shafts its rockers swing on; and over each cylinder what
 * those work ({@link ValveRow}). Made once and its parts kept, so it can say where each has gone when the crank has
 * turned.
 */
public final class TopEnd {

    private final HeadPlan plan;
    private final Part gasket;
    private final Part head;
    private final Part housing;
    private final Map<Part, DieselCams> cams = new IdentityHashMap<>();
    private final List<ValveRow> rows = new ArrayList<>();
    private final List<Connection> joined = new ArrayList<>();

    /** Its parts, made to {@code top}, on the engine {@code figures} says. */
    public TopEnd(final DieselFigures figures, final TopFigures top) {
        this.plan = new HeadPlan(figures, top);
        this.gasket = gasket();
        final DieselHead made = new DieselHead(plan);
        this.head = made.part();
        join(gasket, "top", head, "face", Joining.BOLTED);
        final List<Vec3> bolts = plan.bolts();
        for (int i = 0; i < bolts.size(); i++) {
            join(head, "bolt " + (i + 1), top.bolt().part(figures.name() + " head bolt " + (i + 1), bolts.get(i),
                    HeadPlan.UP), "head", Joining.BOLTED);
        }
        final CamHousing carries = new CamHousing(plan);
        final Part frame = carries.frame();
        this.housing = frame;
        join(head, "top", frame, "foot", Joining.BOLTED);
        final List<Part> caps = new ArrayList<>();
        for (int j = 0; j <= figures.cylinders().count(); j++) {
            caps.add(carries.cap(j));
            join(frame, "cap " + (j + 1), caps.getLast(), "foot", Joining.BOLTED);
        }
        for (final boolean in : List.of(true, false)) {
            final DieselCams cam = new DieselCams(plan, in);
            final Part turning = cam.part();
            cams.put(turning, cam);
            join(frame, in ? "inlet camshaft" : "exhaust camshaft", turning, "middle", Joining.HINGE);
            final Part shaft = shaft(in);
            join(caps.get(caps.size() / 2), in ? "inlet shaft" : "exhaust shaft", shaft, "middle", Joining.BOLTED);
            for (int k = 0; k < figures.cylinders().count(); k++) {
                rows.add(new ValveRow(plan, in, k, head, shaft));
            }
        }
        rows.forEach(row -> joined.addAll(row.joined()));
    }

    /** It, its gasket the root. */
    public Platform platform() {
        return new Platform("the " + plan.figures().name() + "'s head", gasket, joined);
    }

    /**
     * How far {@code part} has gone from where it was made, the crank turned {@code turned} degrees on from rest: not
     * at all, for a part that does not move.
     */
    public Mat4 moved(final Part part, final double turned) {
        final DieselCams cam = cams.get(part);
        if (cam != null) {
            return cam.moved(turned);
        }
        return rows.stream().filter(row -> row.moves(part)).findFirst().map(row -> row.moved(part, turned))
                .orElseGet(Mat4::new);
    }

    /** Its cylinder head. */
    Part head() {
        return head;
    }

    /** What its camshafts turn in. */
    Part housing() {
        return housing;
    }

    /** The inlets' camshaft, or the exhausts'. */
    Part camshaft(final boolean in) {
        return cams.entrySet().stream().filter(e -> e.getValue().in() == in).findFirst().orElseThrow().getKey();
    }

    /** Whether {@code part} is one of its parts. */
    public boolean has(final Part part) {
        return part == gasket || joined.stream().anyMatch(on -> on.carried() == part);
    }

    /** Whether {@code part} moves when the crank turns. */
    public boolean moves(final Part part) {
        return cams.containsKey(part) || rows.stream().anyMatch(row -> row.moves(part));
    }

    /** Between its head and its block: holed for its cylinders, its bolts and its water. */
    private Part gasket() {
        final DieselFigures figures = plan.figures();
        final HeadCasting cast = plan.top().head();
        final double thick = figures.face() - figures.deck();
        final double end = figures.length();
        final List<List<Spot>> holes = new ArrayList<>(new DieselHead(plan).water());
        for (int k = 0; k < figures.cylinders().count(); k++) {
            holes.add(new Outlines(36).circle(new Spot(0, figures.along(k)), figures.liner().bore() + thick));
        }
        plan.bolts().forEach(b -> holes.add(new Outlines(14).circle(new Spot(b.x(), b.z()), cast.bolts().hole())));
        return new Part(figures.name() + " head gasket", Group.ENGINE, false, List.of(
                new Point("foot", new Vec3(0, figures.deck(), end / 2)),
                new Point("top", new Vec3(0, figures.face(), end / 2))), new Plate(List.of(
                new Spot(-cast.half(), 0), new Spot(cast.half(), 0), new Spot(cast.half(), end),
                new Spot(-cast.half(), end)), holes, new Vec3(0, figures.deck() + thick / 2, 0), new Vec3(1, 0, 0),
                HeadPlan.ALONG, thick).mesh(), plan.top().bolt().made()).as(new EngineParts.HeadGasket());
    }

    /** What the inlets' or the exhausts' rockers swing on, from the first cap to the last. */
    private Part shaft(final boolean in) {
        final DieselFigures figures = plan.figures();
        final int count = figures.cylinders().count();
        final Spot at = plan.swinging(in).pivot();
        final double past = plan.top().housing().wide() / 2;
        final List<Vec3> bolts = new ArrayList<>();
        for (int j = 0; j <= count; j++) {
            bolts.add(plan.at(in, at, figures.main(j)));
        }
        final List<Point> points = new ArrayList<>(List.of(
                new Point("middle", plan.at(in, at, figures.main(count / 2)))));
        for (int k = 0; k < count; k++) {
            points.add(new Point(plan.called(in, "rocker", k), plan.at(in, at, figures.along(k))));
        }
        return plan.top().rockers().shaft().part(figures.name() + (in ? " inlet" : " exhaust") + " rocker shaft",
                plan.at(in, at, figures.main(count) - past), plan.at(in, at, figures.main(0) + past), bolts,
                HeadPlan.UP, points);
    }

    private void join(final Part carrier, final String on, final Part carried, final String to, final Joining how) {
        joined.add(new Connection(carried.name() + " on " + carrier.name() + ", " + on, carrier, on, carried, to, how));
    }
}
