package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.Flange;
import melons.innocent.vehiclelab.forms.Shapes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A shaft with a double joint: bent half and half there, however far what it drives goes; not bent at all where it runs
 * straight; and as much out of its sleeve as it is longer.
 */
class DoubleJointShaftTest {

    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private final Flange from = new Flange(new Vec3(0, 0, 0), AHEAD);
    private final DoubleJointShaft shaft = new DoubleJointShaft(from, at(0, 100), 8, new ShaftSize(new JointSize(),
            new Tubing(3, 0.2), 15, 2, 20), new Shapes(12));

    private Flange at(final double up, final double ahead) {
        return new Flange(new Vec3(0, up, ahead), AHEAD.times(-1));
    }

    @Test
    void notBentWhereItRunsStraight() {
        assertArrayEquals(new double[] {0, 0}, shaft.bent(shaft.to()), 1e-5);
        assertArrayEquals(new double[] {0, 0}, shaft.halves(shaft.to()), 1e-5);
        assertEquals(100, shaft.length(), 1e-9);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-30, -10, 5, 25})
    void bentAlikeAtBothHalvesOfItsDoubleJoint(final double up) {
        final double[] halves = shaft.halves(at(up, 98));
        assertEquals(halves[0], halves[1], 1e-6);
        assertEquals(shaft.bent(at(up, 98))[0], halves[0] + halves[1], 1e-6);
    }

    @Test
    void outOfItsSleeveAsMuchAsItIsLonger() {
        assertEquals(1.5, shaft.slid(at(0, 101.5)), 1e-9);
        assertEquals(shaft.held(shaft.to()) - 1.5, shaft.held(at(0, 101.5)), 1e-9);
        assertEquals(-2, shaft.slid(at(0, 98)), 1e-9);
    }
}
