package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.existences.AirAndFuel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The truck's exhaust: as big as is listed and asked for such a truck; clear of the ground, of the front wheel however
 * it is turned, and of the driven ones; no further out than the wheels; and clear of the engine as that rocks.
 */
@Tag("slow")
class TruckExhaustTest {

    private static final double INCH = 2.54;
    private final DrivenTruck truck = new DrivenTruck();
    private final TruckExhaust exhaust = truck.exhaust();
    private final Map<PartAt, Vec3> placed = truck.assembled().placed();

    @Test
    void asBigAsIsListedAndAskedForSuchATruck() {
        assertEquals(4, 2 * exhaust.down().out() / INCH, 0.01);
        assertEquals(5, 2 * exhaust.tail().out() / INCH, 0.01);
        assertEquals(0.065, exhaust.tail().wall() / INCH, 0.001);
        assertTrue(2 * exhaust.cleaner().size().half() < 35.5 * INCH && exhaust.cleaner().size().wide() < 32.2 * INCH);
    }

    @Test
    void theBoxClearOfTheGroundAndOfTheFrontWheelHoweverItIsTurned() {
        final PartAt box = one("exhaust box");
        final PartAt tyre = one("right front tyre");
        assertTrue(least(box, Vec3::y) > 28, "over the ground " + least(box, Vec3::y));
        assertTrue(most(box, Vec3::x) < most(tyre, Vec3::x), "no further out than the wheel");
        final Vec3 pin = placed.get(one("right front king pin"));
        final double reach = tyre.shape().form().points().stream().map(p -> p.plus(placed.get(tyre)))
                .mapToDouble(p -> Math.hypot(p.x() - pin.x(), p.z() - pin.z())).max().orElseThrow();
        final double front = placed.keySet().stream().filter(p -> p.part().is(new FrameParts.ExhaustBracket())
                || p == box).mapToDouble(p -> most(p, Vec3::z)).max().orElseThrow();
        assertTrue(pin.z() - reach - front > 15, "behind the wheel " + (pin.z() - reach - front));
    }

    @Test
    void theTailpipeOutAheadOfTheDrivenWheels() {
        final PartAt tail = one(TruckExhaust.TAIL);
        assertTrue(least(tail, Vec3::z) > most(one("right first rear outer tyre"), Vec3::z) + 15);
        assertTrue(least(tail, Vec3::y) > 45);
        assertTrue(exhaust.tail().ends().x() > 0.99, "out to the side");
        assertTrue(most(tail, Vec3::x) < 118);
    }

    /** Two centimetres each way at least between what is fixed to the frame and the engine and gearbox. */
    @Test
    void whatIsFixedToTheFrameClearOfTheEngineAsItRocks() {
        final PartAt down = one(TruckExhaust.DOWN);
        final Vec3 at = placed.get(down);
        for (final PartAt part : placed.keySet()) {
            if (part.part().group() == Group.ENGINE && !part.said().contains("mount")
                    || part.said().startsWith("Truck gearbox")) {
                final double near = nearest(down, at, part);
                assertTrue(near > 2, part.said() + " " + near);
            }
        }
    }

    @Test
    void aboutAsHeavyAsItShouldBeWithNothingInTheBox() {
        final Weighing weighing = new Weighing();
        double all = 0;
        for (final PartAt part : placed.keySet()) {
            if (part.part().is(new ServiceParts.Exhausts()) || part.part().is(new AirAndFuel.ExhaustManifolds())) {
                all += weighing.kilograms(part.part());
            }
        }
        assertTrue(all > 90 && all < 170, "kg, the engine's manifold too: " + all);
    }

    private double nearest(final PartAt pipe, final Vec3 at, final PartAt other) {
        final Vec3 there = placed.get(other);
        return other.shape().form().points().stream().map(p -> p.plus(there)).filter(p -> p.x() > 10)
                .mapToDouble(p -> pipe.shape().form().points().stream()
                        .mapToDouble(q -> q.plus(at).minus(p).length()).min().orElseThrow()).min().orElse(100);
    }

    private PartAt one(final String said) {
        return placed.keySet().stream().filter(p -> p.said().equals(said)).findFirst().orElseThrow();
    }

    private double most(final PartAt part, final ToDoubleFunction<Vec3> way) {
        return part.shape().form().points().stream().map(p -> p.plus(placed.get(part))).mapToDouble(way).max()
                .orElseThrow();
    }

    private double least(final PartAt part, final ToDoubleFunction<Vec3> way) {
        return -most(part, p -> -way.applyAsDouble(p));
    }
}
