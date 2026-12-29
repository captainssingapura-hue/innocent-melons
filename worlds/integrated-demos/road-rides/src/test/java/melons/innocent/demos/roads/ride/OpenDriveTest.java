package melons.innocent.demos.roads.ride;

import com.example.fxsuite.texture.touch.Touches;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.maps.testroads.LevelLand;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** A base with no road on it, driven over from where the run says. */
class OpenDriveTest {

    private final OpenDrive drive = new OpenDrive(new BaseWalk(new Base("Level land", "level land",
            new LevelLand().relief(), List.of(), List.of(), new Called(), below -> below, "0,0,0")));

    private final Controls controls = new Controls(new Garage(new MockCar(new GlmCar(false))));

    /** It stood on land that is {@code high} metres up, where {@code start} says. */
    private Rough stood(final String start, final double high) {
        final Around nothing = new Around(Scene::new, new Touches().table(), controls, new GroundIs("dry"));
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

    /** How far, in degrees, what is over {@code car} is from what faces out of ground that leans so to the west. */
    private double off(final Rough car, final double leans) {
        final Spot faces = new Spot(-Math.sin(leans), Math.cos(leans), 0);
        final Spot over = car.moves().turned().turned(new Spot(0, 1, 0));
        return Math.toDegrees(Math.acos(Math.min(1, over.dot(faces))));
    }

    @Test
    void onASlopeItIsStoodAsTheSlopeLeansAndSoItIsWhenSetUpright() {
        final double leans = Math.toRadians(30);
        final Around nothing = new Around(Scene::new, new Touches().table(), controls, new GroundIs("dry"));
        for (final String heading : List.of("0,0,0", "0,0,90", "0,0,180", "0,0,215")) {
            final SetDown down = new SetDown(new MockCar(new GlmCar(false)), drive.from(heading), false, nothing,
                    (x, z) -> x * Math.tan(leans));
            assertEquals(0, off(down.first(), leans), 1e-3, heading);
            assertEquals(0, off(down.upright(down.first()), leans), 1e-3, heading);
        }
    }

    @Test
    void besideAWallItIsStoodLevel() {
        final Around nothing = new Around(Scene::new, new Touches().table(), controls, new GroundIs("dry"));
        final Rough car = new SetDown(new MockCar(new GlmCar(false)), drive.from("0,0,0"), false, nothing, (x, z) -> x
                > 50 ? 400 : 0).first();
        assertEquals(0, off(car, 0), 1e-3);
    }

    @Test
    void aStartThatDoesNotSayWhichWayItHeadsIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> drive.from("120,-40"));
    }
}
