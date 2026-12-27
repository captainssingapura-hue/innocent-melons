package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.existences.EngineParts;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The truck's diesel's brake: off, its rockers go on swinging and no valve opens for them; on, the rear exhaust valve
 * of each cylinder opens as its air is squeezed most, that one alone, the front three cylinders' and the rear three's
 * each by themselves; no valve down on a piston; each roller on its lobe; and nothing in anything else.
 */
class EngineBrakeTest {

    private static final double TOUCHING = 0.05;
    private static final double FINE = 0.12;
    private static final Braking OFF = new Braking(false, false);
    private static final Braking ON = new Braking(true, true);

    private final DieselFigures six = new TruckDiesels().six();
    private final TopFigures figures = new TruckHeads().six();
    private final BrakeFigures brake = figures.brake();
    private final HeadPlan plan = new HeadPlan(six, figures);
    private final TopEnd top = new TopEnd(six, figures);
    private final List<Part> parts = new Assembly(top.platform()).assembled().placed().keySet().stream()
            .map(PartAt::part).toList();

    @Test
    void sevenPartsACylinderABarAndTwoValves() {
        final List<Part> its = parts.stream().filter(top::brakes).toList();
        assertEquals(6 * 7 + 1 + 2, its.size());
        final double kilograms = its.stream().mapToDouble(p -> new Weighing().kilograms(p)).reduce(0, Double::sum);
        assertTrue(kilograms > 5 && kilograms < 12, kilograms + " in all");
        assertEquals(6 * 4, its.stream().filter(p -> top.moves(p) && !p.is(new EngineParts.EngineBrakeSpring()))
                .count(), "a pin, a rocker, a piston and a screw each");
    }

    @Test
    void offItsRockersSwingAndNoValveOpensForThem() {
        double nearest = 9;
        for (int turned = 0; turned < 720; turned += 4) {
            assertEquals(plan.lift(false, 0, turned), plan.rear(0, turned, OFF), 1e-12);
            nearest = Math.min(nearest, gap(turned, OFF));
        }
        assertEquals(brake.gap() - brake.times().most(), nearest, 0.02, "as near as its piston comes to the pin");
        assertTrue(brake.gap() > brake.times().most() + 0.1);
    }

    /** A tool of 4.6 mm sets the gap, both its lobes away: as the air goes in. */
    @Test
    void itsGapAsTheMakersToolSetsIt() {
        assertEquals(0.46, brake.gap(), 1e-9);
        assertEquals(0.46, gap(500, OFF), 1e-6);
        assertEquals(0.46 - brake.stroke(), gap(500, ON), 1e-6);
    }

    @Test
    void onTheRearValveOpensAsTheAirIsSqueezedMost() {
        for (int k = 0; k < 6; k++) {
            final double fires = six.cylinders().order().indexOf(k + 1) * 120;
            assertEquals(0, plan.rear(k, fires - 100, ON), "shut as it begins to come up");
            assertTrue(plan.rear(k, fires - 40, ON) > 0.2, "open before it is up");
            assertEquals(0, plan.rear(k, fires + 30, ON), "shut as it goes down");
            assertEquals(plan.lift(false, k, fires + 270), plan.rear(k, fires + 270, ON), "and as ever after");
        }
        final Part front = named("exhaust valve 1, front");
        final Part rear = named("exhaust valve 1, rear");
        assertEquals(0, down(front, 680), 1e-9, "the front one shut");
        assertEquals(0, down(named("exhaust valve bridge 1"), 680), 1e-9, "the bridge still");
        assertEquals(0.26, down(rear, 680), 1e-9);
        assertEquals(0.26, down(named("exhaust bridge pin 1"), 680), 1e-9);
        assertEquals(down(front, 250), down(rear, 250), 1e-9, "both as the gases go out");
        assertEquals(down(front, 250), down(named("exhaust bridge pin 1"), 250), 1e-9);
    }

    @Test
    void eachHalfByItself() {
        for (int k = 0; k < 6; k++) {
            final double open = six.cylinders().order().indexOf(k + 1) * 120 - 40;
            assertEquals(k < 3, plan.rear(k, open, new Braking(true, false)) > 0, "the front three's, " + (k + 1));
            assertEquals(k >= 3, plan.rear(k, open, new Braking(false, true)) > 0, "the rear three's, " + (k + 1));
        }
    }

    @Test
    void onNoValveDownOnItsPiston() {
        double nearest = 9;
        for (int turned = 0; turned < 720; turned++) {
            for (int k = 0; k < 6; k++) {
                final double crown = new Throws(six).small(k, turned).y() + six.piston().pin();
                nearest = Math.min(nearest, six.face() - plan.rear(k, turned, ON) - crown);
            }
        }
        assertTrue(nearest > 0.03, "a valve " + nearest + " from a piston");
    }

    @Test
    void eachRollerOnItsLobeAllTheWayRound() {
        final DieselCams cams = new DieselCams(plan, false);
        final Vec3 middle = plan.at(false, plan.swinging(false).cam(), 0);
        for (final int k : List.of(0, 4)) {
            final List<Vec3> lobe = cams.braking(k).stream().map(s -> middle.plus(new Vec3(s.u(), s.v(), 0))).toList();
            for (int turned = 0; turned < 720; turned += 5) {
                final double pushed = brake.pushed(plan.since(k, turned));
                final Vec3 at = plan.at(false, plan.swinging(false).roller(pushed), 0);
                final Mat4 carry = cams.moved(turned);
                double nearest = 99;
                for (int i = 0; i < lobe.size(); i++) {
                    nearest = Math.min(nearest, from(at, carried(carry, lobe.get(i)), carried(carry,
                            lobe.get((i + 1) % lobe.size()))));
                }
                assertEquals(brake.rocker().fork().roller().u(), nearest, 0.01, "roller " + (k + 1) + " at " + turned);
            }
        }
    }

    @Test
    void nothingInAnythingElseOnOrOff() {
        final List<Part> near = parts.stream().filter(this::first).toList();
        final List<String> wrong = new ArrayList<>();
        for (final Braking braking : List.of(OFF, ON)) {
            for (final int turned : List.of(0, 200, 250, 300, 650, 680, 710)) {
                final List<Mesh> now = near.stream().map(p -> new Merged(List.of(new Merged.Placed(p.form(),
                        top.moved(p, turned, braking)))).mesh()).toList();
                for (int a = 0; a < near.size(); a++) {
                    for (int b = a + 1; b < near.size(); b++) {
                        if ((top.brakes(near.get(a)) || top.brakes(near.get(b)))
                                && new Shared(now.get(a), now.get(b), FINE).volume() > TOUCHING) {
                            wrong.add(braking + " " + turned + ": " + near.get(a).name() + " in "
                                    + near.get(b).name());
                        }
                    }
                }
            }
        }
        assertEquals(List.of(), wrong);
    }

    /** Whether {@code part} is one of the first cylinder's, or is along all of them. */
    private boolean first(final Part part) {
        final String n = part.name();
        return !n.contains("bolt") && !n.contains("inlet") && !n.endsWith("cylinder head")
                && List.of(" 2", " 3", " 4", " 5", " 6", " 7").stream()
                .noneMatch(end -> n.endsWith(end) || n.contains(end + ","));
    }

    /** How far the first piston's foot is over the first pin, right over its middle. */
    private double gap(final int turned, final Braking braking) {
        final Part piston = named("engine brake piston 1");
        final Vec3 foot = piston.point("on").at().minus(HeadPlan.UP.times(brake.foot()));
        final Part pin = named("exhaust bridge pin 1");
        final Vec3 end = pin.point("on").at().plus(HeadPlan.UP.times(brake.pin().length()));
        return carried(top.moved(piston, turned, braking), foot).y()
                - carried(top.moved(pin, turned, braking), end).y();
    }

    /** How far down {@code part} has gone, the brake on. */
    private double down(final Part part, final int turned) {
        return -carried(top.moved(part, turned, ON), new Vec3(0, 0, 0)).y();
    }

    private Vec3 carried(final Mat4 by, final Vec3 p) {
        final Mat4 at = by.times(new Mat4(p));
        return new Vec3(at.at(0, 3), at.at(1, 3), at.at(2, 3));
    }

    /** How far {@code p} is from the line from {@code a} to {@code b}. */
    private double from(final Vec3 p, final Vec3 a, final Vec3 b) {
        final Vec3 way = b.minus(a);
        final double t = Math.clamp(p.minus(a).dot(way) / way.dot(way), 0, 1);
        return p.minus(a.plus(way.times(t))).length();
    }

    private Part named(final String called) {
        return parts.stream().filter(p -> p.name().equals(six.name() + " " + called)).findFirst().orElseThrow();
    }
}
