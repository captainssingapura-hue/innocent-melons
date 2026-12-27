package melons.innocent.extended.cooling;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What cools an engine, each part to its own figures: closed, of a kind, and as big as it is said to be; a radiator the
 * same whichever way its water runs, but turned on its side.
 */
class CoolingPartsTest {

    private static final RadiatorSize SIZE = new RadiatorSize(40, 60, 4, 50, 6, 61, 6, 2, 10, 1);
    private static final Vec3 MIDDLE = new Vec3(0, 100, 50);
    private final Radiator level = new Radiator(MIDDLE, false, SIZE);
    private final Radiator down = new Radiator(MIDDLE, true, SIZE);

    @Test
    void everyOneClosedAndOfAKind() {
        final SupportSize held = new SupportSize(4, 2.5, 3, 7, 2.4, 49);
        final RadiatorSupport support = new RadiatorSupport(down, held, new Vec3(33, 60, 40));
        final EngineFan fan = fan();
        final ChargeCooler air = air();
        for (final Part part : List.of(level.core(), level.tanks(), down.core(), down.tanks(), support.part(),
                support.rubbers(), support.mount("rubber", new ServiceParts.RadiatorRubbers()), fan.clutch(), fan.fan(),
                new DeepShroud(down, new Vec3(0, 100, 42), 25, 3).part(),
                new DeepShroud(down, down.middle().plus(new Vec3(0, 25, -8)), 25, 3).part(), air.core(), air.tanks(),
                new ChargePipe("pipe", List.of(new Vec3(0, 0, 0), new Vec3(30, 0, 0), new Vec3(30, 40, 0)), 5, 0.2, 8)
                        .part())) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        }
    }

    @Test
    void theSameRadiatorWhicheverWayItsWaterRuns() {
        final Weighing weighing = new Weighing();
        assertEquals(weighing.kilograms(level.core()), weighing.kilograms(down.core()), 1e-9);
        assertEquals(weighing.kilograms(level.tanks()), weighing.kilograms(down.tanks()), 1e-3);
        assertEquals(40, level.out(), 1e-9);
        assertEquals(30, level.up(), 1e-9);
        assertEquals(30, down.out(), 1e-9);
        assertEquals(40, down.up(), 1e-9);
    }

    /** Across, in high on the right and out low on the left; down, in on top at the right, out below at the left. */
    @Test
    void theWaterInAboveAndOutBelowOnTheOtherSide() {
        for (final Radiator radiator : List.of(level, down)) {
            final Vec3 in = radiator.inlet().at();
            final Vec3 out = radiator.outlet().at();
            assertTrue(in.x() > 0 && out.x() < 0 && in.y() > MIDDLE.y() && out.y() < MIDDLE.y(), in + " " + out);
            assertEquals(MIDDLE.y() - radiator.bottom(), highest(radiator.tanks(), radiator.pin(true).x() > 35
                    && !radiator.down() ? 1.5 : 0), 1e-9);
        }
        assertEquals(level.inlet().at().minus(MIDDLE).x(), down.inlet().at().minus(MIDDLE).y(), 1e-9);
    }

    /** What stands out of its tanks' top beyond them taken off. */
    private double highest(final Part tanks, final double pin) {
        final double anchor = MIDDLE.y();
        return tanks.form().points().stream().mapToDouble(p -> p.y() + anchor).max().orElseThrow() - anchor - pin;
    }

    @Test
    void theAirCoolersNecksBesideWhateverIsBehindIt() {
        final ChargeCooler air = air();
        assertEquals(0, air.neck(1).at().plus(air.neck(-1).at()).x(), 1e-9);
        assertTrue(air.neck(1).at().x() - 5 > 50, "past what is 50 cm out");
        assertEquals(-1, air.neck(1).way().z(), 1e-9);
        assertEquals(0, air.tanks().point("in").at().minus(air.tanks().point("out").at()).minus(air.neck(1).at()
                .minus(air.neck(-1).at())).length(), 1e-9);
    }

    @Test
    void theFanAsFarRoundAsSaidWhereverItsEngineIs() {
        final EngineFan fan = fan();
        final double reach = fan.fan().form().points().stream().mapToDouble(p -> Math.hypot(p.x() - fan.middle().x(),
                p.y() - fan.middle().y())).max().orElseThrow();
        assertEquals(27, reach, 0.5);
        assertEquals(10 + 26, fan.middle().z(), 1e-9);
    }

    private EngineFan fan() {
        return new EngineFan(new Carrying(new Mat4(new Vec3(1, 2, 10))), new Spot(3, 4), new FanSize(
                new FanSize.Clutch(15, 17.85, 22.5, 27.5, 2.6, 7.4, 8.6, 5), 26, 27, 10, 0.5, 9, 28, 2.6, 4.4));
    }

    private ChargeCooler air() {
        return new ChargeCooler(MIDDLE, new ChargeSize(41, 87, 5.7, 34, 0.9, 14, 25, 7, 0.4,
                new ChargeSize.Neck(61, 7.7, 5.08, 6), new ChargeSize.Lugs(52, 36, 1.1), 2.4));
    }
}
