package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.fxsuite.texture.touch.Touches;
import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.testroads.LevelLand;
import melons.innocent.physics.existences.Contacts;
import org.junit.jupiter.api.Test;

/** A base with no road on it, driven over from where the run says. */
class OpenDriveTest {

    private final OpenDrive drive = new OpenDrive(new Base("Level land", "level land", new LevelLand().relief(),
            List.of(), List.of(), new Called(), below -> below, "0,0,0"));

    /** It stood on land that is {@code high} metres up, where {@code start} says. */
    private Rough stood(final String start, final double high) {
        final Around nothing = new Around(Scene::new, new Touches().table(), new Contacts.OffRoadTyre());
        return new SetDown(new MockCar(new GlmCar(false)), drive.from(start), false, nothing, (x, z) -> high * 100)
                .first();
    }

    @Test
    void itBeginsWhereItIsSaidHeadingAsItIsSaid() {
        final Rough car = stood("120, -40, 90, 130", 50);
        assertEquals(120, car.nought().across(), 1e-6);
        assertEquals(-40, car.nought().along(), 1e-6);
        assertEquals(0, car.ahead().minus(new Spot(1, 0, 0)).length(), 1e-6);
    }

    @Test
    void whereTheLandIsHigherThanWasThoughtItIsStoodOnThat() {
        assertEquals(stood("0,0,0", 50).nought().up() + 7, stood("0,0,0", 57).nought().up(), 1e-6);
    }

    @Test
    void aStartThatDoesNotSayWhichWayItHeadsIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> drive.from("120,-40"));
    }
}
