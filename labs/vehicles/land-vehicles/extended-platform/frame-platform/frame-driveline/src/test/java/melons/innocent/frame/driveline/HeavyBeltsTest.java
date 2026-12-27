package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.axles.RollingFrame;
import melons.innocent.frame.spec.FrameSize;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.existences.AccessoryParts;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the heavy pickup's engine turns by its belts and what cools it: its belts as they are sold for it, far enough
 * round all they turn and clear of what they only pass; its radiator as big as its listing; and its one fan clear of
 * the shroud though the engine rocks.
 */
class HeavyBeltsTest {

    private static final double INCH = 2.54;

    private final HeavyDriven driven = new HeavyDriven(new RollingFrame(new PickupFrame(FrameSize.HEAVY)));
    private final HeavyBelts belts = driven.belts();
    private final HeavyCooling cooling = new HeavyCooling(belts);

    @Test
    void itsBeltInTheOrderAndOfTheLengthItsEngineIsSoldWith() {
        assertEquals(List.of(BeltLayout.What.CRANK, BeltLayout.What.TENSIONER, BeltLayout.What.PUMP,
                BeltLayout.What.UPPER_IDLER, BeltLayout.What.ALTERNATOR, BeltLayout.What.IDLER,
                BeltLayout.What.STEERING), belts.main().all().stream().map(BeltLayout.Turned::what).toList());
        assertEquals(80.20, belts.main().line().length() / INCH, 0.1);
    }

    @Test
    void eachBeltFarEnoughRoundWhatItTurns() {
        assertTrue(wrapped(belts.main(), BeltLayout.What.CRANK) > 120);
        for (final BeltLayout.What what : List.of(BeltLayout.What.ALTERNATOR, BeltLayout.What.PUMP,
                BeltLayout.What.STEERING)) {
            assertTrue(wrapped(belts.main(), what) > 160, what + ": " + wrapped(belts.main(), what));
        }
        assertTrue(wrapped(belts.climate(), BeltLayout.What.CRANK) > 170);
        assertTrue(wrapped(belts.climate(), BeltLayout.What.COMPRESSOR) > 170);
    }

    private double wrapped(final BeltLayout layout, final BeltLayout.What what) {
        return Math.toDegrees(layout.line().wrapped(layout.all().indexOf(layout.of(what))));
    }

    /** Pulleys on one belt are a centimetre and a half apart, or more. */
    @Test
    void itsPulleysClearOfEachOther() {
        for (final BeltLayout layout : List.of(belts.main(), belts.climate())) {
            for (final BeltLayout.Turned one : layout.all()) {
                layout.all().stream().filter(t -> t != one).forEach(other -> assertTrue(
                        apart(one.at(), other.at()) > one.round() + other.round() + 1.5, one + " " + other));
            }
        }
    }

    private double apart(final Spot a, final Spot b) {
        return Math.hypot(a.u() - b.u(), a.v() - b.v());
    }

    @Test
    void itsRadiatorAsBigAsItsListingAndOverTheRails() {
        final Radiator radiator = cooling.radiator();
        assertEquals(29.4, 2 * radiator.size().half() / INCH, 0.1);
        assertEquals(26.5, radiator.size().high() / INCH, 0.1);
        assertTrue(radiator.bottom() > driven.rolling().frame().upright().at(radiator.middle().z()).far() + 3);
        assertTrue(radiator.inlet().at().x() < 0 && radiator.outlet().at().x() > 0, "in on the left, out on the right");
        assertTrue(radiator.inlet().at().y() > radiator.outlet().at().y() + 45, "in high, out low");
    }

    /** By more than the engine rocks. */
    @Test
    void itsFanClearOfItsShroudAndWithinItsCore() {
        final Vec3 middle = cooling.fan().middle();
        final double ring = cooling.shroud().ring();
        final double reach = cooling.fan().fan().form().points().stream()
                .mapToDouble(p -> Math.hypot(p.x() - middle.x(), p.y() - middle.y())).max().orElseThrow();
        assertTrue(ring - reach > 1.4, "clear by " + (ring - reach));
        final Radiator radiator = cooling.radiator();
        final double up = Math.abs(middle.y() - radiator.middle().y());
        assertTrue(up + ring < radiator.size().high() / 2 && ring < radiator.size().half(), "no wider than the core");
    }

    @Test
    void oneOfEachAndNoneOfTheLightOnes() {
        final var kinds = driven.assembled().placed().keySet().stream().flatMap(p -> p.part().kind().stream()).toList();
        for (final var one : Stream.of(new AccessoryParts.PowerSteeringPump(), new AccessoryParts.BeltAlternator(),
                new AccessoryParts.ClimateCompressor(), new AccessoryParts.CrankPulley(), new ServiceParts.FanClutch(),
                new ServiceParts.CoolingFan(), new ServiceParts.RadiatorCore()).toList()) {
            assertEquals(1, kinds.stream().filter(one::equals).count(), one.toString());
        }
        assertEquals(2, kinds.stream().filter(new AccessoryParts.AccessoryBelt()::equals).count());
    }

    @Test
    void eachAboutAsHeavyAsItShouldBe() {
        final Weighing weighing = new Weighing();
        assertEquals(5, weighing.kilograms(belts.held().alternator()), 2);
        assertEquals(5, weighing.kilograms(belts.held().compressor()), 2);
        assertEquals(4.5, weighing.kilograms(cooling.fan().clutch()), 1.5);
        final Radiator radiator = cooling.radiator();
        final double all = weighing.kilograms(radiator.core()) + weighing.kilograms(radiator.tanks());
        assertTrue(all > 3.5 && all < 9, "without its fins or its water: " + all);
    }
}
