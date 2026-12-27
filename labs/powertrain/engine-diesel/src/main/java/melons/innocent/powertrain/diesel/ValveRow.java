package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.RockerArm;
import melons.innocent.powertrain.parts.Squeezed;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleFunction;

/**
 * What one rocker of a diesel's works: the rocker, the bridge under its nose, and the two valves under that, each with
 * its spring, its guide and the seat it shuts on. Made once and kept, so it can say how far each has gone.
 */
final class ValveRow {

    private final HeadPlan plan;
    private final boolean in;
    private final int k;
    private final Map<Part, DoubleFunction<Mat4>> moving = new IdentityHashMap<>();
    private final List<Part> behind = new ArrayList<>();
    private final Part rear;
    private final List<Connection> joined = new ArrayList<>();

    /** Cylinder {@code k}'s inlets or exhausts, on {@code head}, their rocker on {@code shaft}. */
    ValveRow(final HeadPlan plan, final boolean in, final int k, final Part head, final Part shaft) {
        this.plan = plan;
        this.in = in;
        this.k = k;
        final Part front = valve(1, head);
        this.rear = valve(-1, head);
        bridge(front);
        rocker(shaft);
    }

    /** How its parts are joined. */
    List<Connection> joined() {
        return List.copyOf(joined);
    }

    /** Whether {@code part} is one of its that move. */
    boolean moves(final Part part) {
        return moving.containsKey(part);
    }

    /** The valve behind. Its point: where its stem ends, "tip". */
    Part rear() {
        return rear;
    }

    /**
     * How far {@code part}, one that moves, has gone, the crank turned {@code turned} degrees on from rest: the valve
     * behind farther than the other, if it is an exhaust and its brake is on.
     */
    Mat4 moved(final Part part, final double turned, final Braking braking) {
        final boolean braked = !in && behind.stream().anyMatch(p -> p == part);
        return moving.get(part).apply(braked ? plan.rear(k, turned, braking) : plan.lift(in, k, turned));
    }

    private Part valve(final int end, final Part head) {
        final TopFigures.Row row = plan.top().row(in);
        final TopFigures.Valves both = plan.top().valves();
        final Vec3 seat = plan.seat(in, k, end);
        final Vec3 up = HeadPlan.UP;
        final double foot = plan.top().head().high();
        final String on = plan.called(in, "valve", k) + (end > 0 ? ", front" : ", rear");
        final Part bare = row.valve().part(called("valve", end), s -> seat.plus(up.times(s)));
        final Part valve = pointed(bare, new Point("tip", seat.plus(up.times(row.valve().tip()))));
        final Part spring = both.spring().part(called("valve spring", end), s -> seat.plus(up.times(s)), foot, up);
        join(head, on, row.seat().part(called("valve seat", end), seat, up), "foot", Joining.SEATED);
        join(head, on, both.guide().part(called("valve guide", end), seat, up), "seat", Joining.SEATED);
        join(head, on, valve, "seat", Joining.SLIDING);
        join(head, on + ", spring", spring, "seat", Joining.SEATED);
        moving.put(valve, lift -> new Mat4(up.times(-lift)));
        moving.put(spring, lift -> new Squeezed(seat.plus(up.times(foot)), up, both.spring().fitted()).by(lift));
        if (end < 0) {
            behind.addAll(List.of(valve, spring));
        }
        return valve;
    }

    private void bridge(final Part on) {
        final TopFigures.Valves both = plan.top().valves();
        final Part bridge = both.bridge().bored(called("valve bridge", 0), plan.at(in, new Spot(both.out(), both.top()),
                plan.figures().along(k)), both.top() - plan.top().row(in).valve().tip(), HeadPlan.ALONG, HeadPlan.UP,
                in ? 0 : plan.top().brake().bore());
        join(on, "tip", bridge, "tip", Joining.SEATED);
        moving.put(bridge, lift -> new Mat4(HeadPlan.UP.times(-lift)));
    }

    private void rocker(final Part shaft) {
        final TopFigures.Rockers r = plan.top().rockers();
        final Swinging swinging = plan.swinging(in);
        final Spot nose = swinging.nose(0);
        final Spot roller = swinging.roller(0);
        final RockerArm arm = new RockerArm(new RockerArm.Hub(swinging.pivot(), r.hub().u(),
                r.shaft().outer() + plan.top().housing().clear(), r.hub().v()), List.of(
                new RockerArm.Arm(new Spot(nose.u(), nose.v() + r.raised()), r.end(), r.thick(), 0),
                new RockerArm.Arm(roller, r.end(), r.fork().v(), r.fork().u())), List.of(
                new RockerArm.Roller(nose, r.nose() - plan.top().row(in).lash(), r.thick() * 0.45),
                new RockerArm.Roller(roller, r.roller(), plan.top().cams().lobe() / 2),
                new RockerArm.Roller(roller, r.pin(), r.fork().u() + r.fork().v() / 2)), r.round(), r.made());
        final double z = plan.figures().along(k);
        final Part rocker = arm.part(called("rocker", 0), s -> plan.at(in, s, z), new Vec3(plan.side(in), 0, 0),
                HeadPlan.UP);
        final Vec3 pivot = plan.at(in, swinging.pivot(), z);
        join(shaft, plan.called(in, "rocker", k), rocker, "pivot", Joining.HINGE);
        moving.put(rocker, lift -> new Mat4(pivot).times(new Turned(HeadPlan.ALONG,
                plan.side(in) * Math.toDegrees(swinging.turned(lift))).matrix()).times(new Mat4(pivot.times(-1))));
    }

    /** What its {@code what} is called: the one ahead of a pair ({@code end} 1), the one behind (-1), or the only. */
    private String called(final String what, final int end) {
        return plan.figures().name() + " " + plan.called(in, what, k)
                + (end == 0 ? "" : end > 0 ? ", front" : ", rear");
    }

    /** {@code part} with one more point. */
    private Part pointed(final Part part, final Point point) {
        final List<Point> points = new ArrayList<>(part.points());
        points.add(point);
        return new Part(part.name(), part.group(), part.paired(), points, part.form(), part.made())
                .as(part.kind().orElseThrow());
    }

    private void join(final Part carrier, final String on, final Part carried, final String to, final Joining how) {
        joined.add(new Connection(carried.name() + " on " + carrier.name() + ", " + on, carrier, on, carried, to, how));
    }
}
