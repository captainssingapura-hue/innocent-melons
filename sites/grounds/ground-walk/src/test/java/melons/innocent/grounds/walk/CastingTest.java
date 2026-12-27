package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Which of many things cast a shadow: those round the eye, one that only reaches in from outside too, by their places
 * in the order they were given; others as the eye goes on; the same however high it is over them; and all of them,
 * where a run says no end to it.
 */
class CastingTest {

    private final List<Bounds> boxes = List.of(new Bounds(new Spot(0, 0, 0), 500), new Bounds(new Spot(90_000, 0, 0),
            500), new Bounds(new Spot(150_000, 0, 0), 60_000), new Bounds(new Spot(0, 0, 400_000), 500));

    private TreeSet<Integer> near(final double within, final Vec3 eye) {
        return new TreeSet<>(new Casting(boxes, within).near(eye));
    }

    @Test
    void whatIsRoundTheEyeCastsAndWhatIsFurtherOffDoesNot() {
        assertEquals(new TreeSet<>(List.of(0, 1, 2)), near(100_000, new Vec3(0, 0, 0)));
        assertEquals(new TreeSet<>(List.of(0, 1, 2)), near(100_000, new Vec3(0, 900_000, 0)), "from high over them");
        assertEquals(new TreeSet<>(List.of(3)), near(100_000, new Vec3(0, 0, 350_000)));
        assertEquals(new TreeSet<>(List.of(0, 1, 2, 3)), near(Double.POSITIVE_INFINITY, new Vec3(0, 0, 0)));
    }
}
