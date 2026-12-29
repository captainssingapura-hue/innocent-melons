package melons.innocent.demos.roads.ride;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A vehicle off the road is seen from where it is asked to be, and looked round from there. */
class LookingTest {

    private static final double SECOND = 1;
    private final UsualVehicle van = new UsualVehicle(new Vehicles.MicroVan());

    private Step pressed(final String... keys) {
        return new Step(Set.of(), List.of(keys), 0, 0, false, 0, 0, false);
    }

    private Step held(final double turn, final double tilt, final String... keys) {
        return new Step(Set.of(keys), List.of(), turn, tilt, false, 0, 0, false);
    }

    private Looking from(final View view) {
        return new Looking(van).stepped(pressed("VIEW-" + view.ordinal()), SECOND);
    }

    /** The van seen as {@code how} says, turned {@code turned}, over ground at nought. */
    private Camera seen(final Looking how, final Turn turned) {
        final RoughShown it = new RoughShown(new Vec3(0, 0, 0), new Vec3(0, 60, -100), turned, List.of(), 0,
                Optional.empty(), Optional.empty());
        return new Cameras(van).camera(how, it, new Vec3(0, 150, -100), (x, z) -> 0);
    }

    @Test
    void vTakesEachViewInTurnAndTheFirstAgain() {
        Looking now = new Looking(van);
        for (int k = 1; k <= View.values().length; k++) {
            now = now.stepped(pressed("V"), SECOND);
            assertEquals(View.values()[k % View.values().length], now.view());
        }
    }

    @Test
    void theMouseAndTheArrowsTurnTheDriversHeadAndCTurnsItBack() {
        final Looking seat = from(View.SEAT);
        final Looking mouse = seat.stepped(held(30, 10), SECOND);
        assertTrue(seen(mouse, new Turn()).ahead().x() > 0.4, "to the right");
        assertTrue(seen(mouse, new Turn()).ahead().y() > 0.1, "and up");
        assertTrue(seen(seat.stepped(held(0, 0, "LEFT"), SECOND), new Turn()).ahead().x() < -0.9, "to the left");
        assertEquals(1, seen(mouse.stepped(pressed("C"), SECOND), new Turn()).ahead().z(), 1e-6);
    }

    @Test
    void aDriverLooksNoFurtherRoundThanANeckAndShouldersTurn() {
        Looking now = from(View.SEAT);
        for (int k = 0; k < 10; k++) {
            now = now.stepped(held(90, 0), SECOND);
        }
        assertTrue(now.round() < 180);
    }

    @Test
    void theDashCamLooksAheadWhateverTheMouseDoes() {
        final Looking dash = from(View.DASH).stepped(held(50, 20, "RIGHT"), SECOND);
        final Camera is = seen(dash, new Turn());
        assertEquals(0, is.ahead().x(), 1e-9);
        assertTrue(is.eye().z() > van.eyes().ahead().z(), "ahead of its driver");
    }

    @Test
    void theCameraOnTheBackTiltsWithItAndTheOneOnTheStickStaysLevel() {
        final Turn leans = new Turn(new Spot(0, 0, 1), 0.3);
        assertTrue(Math.abs(seen(from(View.TAIL), leans).right().y()) > 0.25);
        assertEquals(0, seen(from(View.ROUND), leans).right().y(), 1e-9);
        assertTrue(seen(from(View.TAIL), new Turn()).eye().z() < van.sheet().least().along() * 100, "behind it");
    }

    @Test
    void noCameraGoesUnderTheGroundWithItUpsideDown() {
        final Turn over = new Turn(new Spot(0, 0, 1), Math.PI);
        assertTrue(seen(from(View.TAIL), over).eye().y() > 0);
        assertTrue(seen(from(View.ROUND), over).eye().y() > 0);
    }
}
