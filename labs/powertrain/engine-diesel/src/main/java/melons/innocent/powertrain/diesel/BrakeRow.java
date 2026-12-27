package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.BrakeRocker;
import melons.innocent.powertrain.parts.RockerSpacer;
import melons.innocent.powertrain.parts.Squeezed;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * One cylinder's engine brake: a rocker on the exhausts' shaft, its piston, its screw and its spring; the pin it opens
 * the rear valve by; and what keeps it and the exhaust rocker in their places. Made once and kept, so it can say how
 * far each has gone.
 */
final class BrakeRow {

    private final HeadPlan plan;
    private final BrakeFigures figures;
    private final int k;
    private final Map<Part, Moves> moving = new IdentityHashMap<>();
    private final List<Connection> joined = new ArrayList<>();

    /** How far a part has gone: the rear valve lifted so far, the lobe pushing so far, the brake on or not. */
    private interface Moves {
        Mat4 by(double lifted, double pushed, boolean on);
    }

    /** Cylinder {@code k}'s, on {@code shaft}, over the valve {@code rear}. */
    BrakeRow(final HeadPlan plan, final int k, final Part rear, final Part shaft) {
        this.plan = plan;
        this.figures = plan.top().brake();
        this.k = k;
        final Part pin = figures.pin().part(called("exhaust bridge pin"), rear.point("tip").at(), HeadPlan.UP, 0,
                new EngineParts.BridgePin());
        join(rear, "tip", pin, "on", Joining.SEATED);
        moving.put(pin, (lifted, pushed, on) -> new Mat4(HeadPlan.UP.times(-lifted)));
        rocker(rear.point("tip").at().y() + figures.pin().length(), shaft);
        final double half = plan.top().rockers().hub().v() / 2;
        final BrakeRocker.Hub hub = figures.rocker().hub();
        spaced(shaft, figures.ring(), "ring", -half, hub.along() + hub.wide() / 2);
        spaced(shaft, figures.sleeve(), "sleeve", half, sleeved());
    }

    /** How its parts are joined. */
    List<Connection> joined() {
        return List.copyOf(joined);
    }

    /** Whether {@code part} is one of its that move. */
    boolean moves(final Part part) {
        return moving.containsKey(part);
    }

    /** How far {@code part}, one that moves, has gone, the crank turned {@code turned} degrees on from rest. */
    Mat4 moved(final Part part, final double turned, final Braking braking) {
        return moving.get(part).by(plan.rear(k, turned, braking), figures.pushed(plan.since(k, turned)),
                braking.on(k, plan.figures().cylinders().count()));
    }

    /** How far ahead of the cylinder's middle the sleeve ends: at the next cap. */
    private double sleeved() {
        return plan.figures().cylinders().spacing() / 2 - plan.top().housing().wide() / 2;
    }

    /** Its rocker, the pin under that reaching up to {@code pin}; and what is in and on it. */
    private void rocker(final double pin, final Part shaft) {
        final Swinging swinging = plan.swinging(false);
        final double z = plan.figures().along(k);
        final Spot pivot = swinging.pivot();
        final double foot = pin - plan.figures().face() + figures.gap();
        final Part rocker = figures.rocker().part(called("engine brake rocker"), s -> plan.at(false, s, z),
                new Vec3(plan.side(false), 0, 0), HeadPlan.UP, pivot, new Spot(plan.top().valves().out(),
                        foot + figures.foot()), swinging.roller(0));
        join(shaft, "brake rocker " + (k + 1), rocker, "pivot", Joining.HINGE);
        moving.put(rocker, (lifted, pushed, on) -> swung(swinging, pushed));
        final Vec3 down = HeadPlan.UP.times(-1);
        final Part piston = figures.piston().part(called("engine brake piston"),
                rocker.point("cup").at().plus(down.times(figures.foot())), HeadPlan.UP, figures.foot(),
                new EngineParts.EngineBrakePiston());
        join(rocker, "cup", piston, "on", Joining.SLIDING);
        moving.put(piston, (lifted, pushed, on) -> swung(swinging, pushed)
                .times(new Mat4(down.times(on ? figures.stroke() : 0))));
        final Part screw = figures.screw().part(called("engine brake screw"), rocker.point("screw").at()
                .plus(down.times(figures.set())), HeadPlan.UP, figures.set(), new EngineParts.AdjustingScrew());
        join(rocker, "screw", screw, "on", Joining.BOLTED);
        moving.put(screw, (lifted, pushed, on) -> swung(swinging, pushed));
        final Vec3 seat = rocker.point("spring").at();
        final Part spring = figures.spring().part(called("engine brake spring"), s -> seat.plus(HeadPlan.UP.times(s)),
                0, HeadPlan.UP).as(new EngineParts.EngineBrakeSpring());
        join(rocker, "spring", spring, "seat", Joining.SEATED);
        final Squeezed squeezed = new Squeezed(seat.plus(HeadPlan.UP.times(figures.spring().fitted())), down,
                figures.spring().fitted());
        final double arm = figures.rocker().pad().at().u();
        moving.put(spring, (lifted, pushed, on) -> squeezed.by(arm * Math.sin(swinging.turned(pushed))));
    }

    /** Its rocker swung as far as takes its nose {@code pushed} down. */
    private Mat4 swung(final Swinging swinging, final double pushed) {
        final Vec3 pivot = plan.at(false, swinging.pivot(), plan.figures().along(k));
        return new Mat4(pivot).times(new Turned(HeadPlan.ALONG, plan.side(false)
                * Math.toDegrees(swinging.turned(pushed))).matrix()).times(new Mat4(pivot.times(-1)));
    }

    private void spaced(final Part shaft, final RockerSpacer spacer, final String what, final double one,
                        final double other) {
        final Vec3 middle = plan.at(false, plan.swinging(false).pivot(), plan.figures().along(k));
        final Part made = spacer.part(called("exhaust rocker " + what), middle.plus(HeadPlan.ALONG.times(one)),
                middle.plus(HeadPlan.ALONG.times(other)));
        join(shaft, what + " " + (k + 1), made, "on", Joining.SEATED);
    }

    private String called(final String what) {
        return plan.figures().name() + " " + what + " " + (k + 1);
    }

    private void join(final Part carrier, final String on, final Part carried, final String to, final Joining how) {
        joined.add(new Connection(carried.name() + " on " + carrier.name() + ", " + on, carrier, on, carried, to, how));
    }
}
