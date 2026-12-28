package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.JointSize;
import melons.innocent.extended.driveline.ShaftSize;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.powertrain.gearbox.Gearbox;
import melons.innocent.powertrain.gearbox.GearboxSize;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** That the heavy pickup's gearbox and rear shaft are as big as its own are, and the light one's as they were. */
class DriveSizeTest {

    private static final double INCH = 2.54;
    private final DriveSize light = new DriveSize(FrameSize.LIGHT);
    private final DriveSize heavy = new DriveSize(FrameSize.HEAVY);

    @Test
    void theLightOnesAsTheyWere() {
        assertEquals(new GearboxSize(), light.gearbox());
        assertEquals(new ShaftSize(6.03), light.rear());
        assertEquals(3.2, light.rubber());
    }

    @Test
    void theHeavyGearboxAsWideAndAsHighAsItsOwn() {
        final GearboxSize size = heavy.gearbox();
        final double rim = size.bell() + 1.2;
        assertEquals(18.7 * INCH, 2 * rim, 0.2);
        assertEquals(19.5 * INCH, rim + size.pan().floor(), 0.2);
    }

    @Test
    void itsConverterAsBigAndNearlyAsHeavyAsOneListedForIt() {
        final GearboxSize.Converter converter = heavy.gearbox().converter();
        assertEquals(13.32 * INCH, 2 * converter.round(), 0.1);
        assertEquals(8.35 * INCH, converter.hub() - 1.5, 0.1);
        assertEquals(71 * 0.4536, new Weighing().kilograms(gearbox(heavy).converter()), 4);
    }

    /** Each converter turns in its bell clear of it all along, and of the wall behind it. */
    @ParameterizedTest
    @EnumSource(FrameSize.class)
    void theConverterClearOfItsBell(final FrameSize size) {
        final GearboxSize gearbox = new DriveSize(size).gearbox();
        final GearboxSize.Converter converter = gearbox.converter();
        assertTrue(converter.to() < gearbox.bulkhead() - 1);
        for (int k = 1; k < gearbox.casing().size(); k++) {
            final var from = gearbox.casing().get(k - 1);
            final var to = gearbox.casing().get(k);
            for (double along = from.u(); along <= Math.min(to.u(), converter.behind()); along += 0.5) {
                final double inside = from.v() + (to.v() - from.v()) * (along - from.u()) / (to.u() - from.u()) - 0.6;
                assertTrue(inside > converter.round() + 0.5, along + " along: " + inside);
            }
        }
    }

    @Test
    void theHeavyRearJointsAsWideAsThoseSoldForIt() {
        final JointSize joint = heavy.rear().joint();
        assertEquals(4.188 * INCH, joint.apart() + 2 * joint.ear(), 0.05);
        assertEquals(1.188 * INCH, 2 * joint.pin(), 0.05);
    }

    private Gearbox gearbox(final DriveSize size) {
        return new Gearbox(new Vec3(0, 0, 0), new Vec3(0, -20, -79), size.gearbox(), new Shapes(24));
    }
}
