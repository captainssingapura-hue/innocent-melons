package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Machinery;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import org.junit.jupiter.api.Test;

import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What is drawn stands exactly where the scene says it stands, however it is moved and turned. */
class StandingTest {

    private Spot drawn(final Mat4 matrix, final Spot own) {
        return new Spot(matrix.at(0, 0) * own.across() + matrix.at(0, 1) * own.up() + matrix.at(0, 2) * own.along()
                + matrix.at(0, 3), matrix.at(1, 0) * own.across() + matrix.at(1, 1) * own.up() + matrix.at(1, 2)
                * own.along() + matrix.at(1, 3), matrix.at(2, 0) * own.across() + matrix.at(2, 1) * own.up()
                + matrix.at(2, 2) * own.along() + matrix.at(2, 3));
    }

    @Test
    void aPointIsDrawnWhereTheFrameCarriesItHoweverTheFrameIsTurned() {
        final SplittableRandom chance = new SplittableRandom(5);
        for (final double degrees : new double[] {0, 17, 90, 200, -65}) {
            final Frame frame = new Frame(new Spot(300, 180, -4_000), degrees);
            final Mat4 matrix = new Standing(frame).matrix();
            for (int tried = 0; tried < 200; tried++) {
                final Spot own = new Spot(chance.nextDouble(-800, 800), chance.nextDouble(-100, 500),
                        chance.nextDouble(-800, 800));
                assertEquals(0, drawn(matrix, own).minus(frame.outward(own)).length(), 1e-6, degrees + " degrees");
            }
        }
    }

    @Test
    void theGardenOnItsTurntableIsDrawnWhereItStandsAfterItHasTurnedAndGoneAlong() {
        final Ride ride = new Ride();
        Scene scene = ride.scene();
        final Machinery machinery = new Machinery(ride.movers());
        for (int tick = 0; tick < 120 * 14; tick++) {
            scene = machinery.ticked(scene, 1.0 / 120);
        }
        final Frame frame = scene.frame(new Path(Ride.GARDEN));
        final Spot corner = new Spot(500, 0, 750);
        final Spot stands = frame.outward(corner);
        assertEquals(0, drawn(new Standing(frame).matrix(), corner).minus(stands).length(), 1e-6);
        // and it has in truth turned and gone: its corner is nowhere near where it began
        final double gone = stands.minus(ride.scene().frame(new Path(Ride.GARDEN)).outward(corner)).length();
        assertEquals(true, gone > 200, "gone " + gone);
    }
}
