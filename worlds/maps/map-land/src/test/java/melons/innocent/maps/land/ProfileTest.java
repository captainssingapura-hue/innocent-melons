package melons.innocent.maps.land;

import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** How a land goes along a course: as far as the course is long, as high as the land is under it, steep as it is. */
class ProfileTest {

    private static final double SEA = 100_000;

    private final Relief hill = new Cone(0, 0, 4).land();
    /** Over the hill's top, with a corner in it. */
    private final Course over = new Course("over", List.of(new Course.Point(-800, 0), new Course.Point(0, 0),
            new Course.Point(0, 400)));

    @Test
    void itIsAsHighAsTheLandEverySoFarAlong() {
        final Profile profile = new Profile(hill, SEA, over, 30, List.of(), 0);
        assertEquals(1_200, over.length(), 1e-9);
        assertEquals(1_200, profile.length(), 1e-6);
        assertEquals(41, profile.stops().size());
        for (final Profile.Stop stop : profile.stops()) {
            assertEquals((hill.high(100 * stop.at().x(), 100 * stop.at().z()) + SEA) / 100, stop.metres(), 1e-9);
        }
        assertEquals(800, profile.highest().gone(), 30);
        assertEquals(0.25, profile.steep(400, 200), 0.002);
        assertEquals(-0.25, profile.steep(1_000, 200), 0.002);
    }

    @Test
    void itGoesByWhatIsNearIt() {
        final Profile profile = new Profile(hill, SEA, over, 30, List.of(new Spot("far", -400, 300,
                OptionalDouble.empty()), new Spot("last", 50, 390, OptionalDouble.empty()), new Spot("first", -390, -80,
                OptionalDouble.empty())), 100);
        assertEquals(List.of("first", "last"), profile.passed().stream().map(Profile.Passed::name).toList());
        assertEquals(420, profile.passed().getFirst().stop().gone(), 16);
    }

    @Test
    void aDipIsWhereItGoesDownSoFarAndUpAgain() {
        final List<Profile.Stop> stops = new ArrayList<>();
        for (final double metres : new double[] {500, 480, 300, 320, 290, 460, 440, 600, 350, 420}) {
            stops.add(new Profile.Stop(100 * stops.size(), new Course.Point(0, 0), metres));
        }
        final Profile profile = new Profile("ups and downs", stops, List.of());
        assertEquals(List.of(290.0), profile.dips(150).stream().map(Profile.Stop::metres).toList());
        assertEquals(List.of(290.0, 350.0), profile.dips(60).stream().map(Profile.Stop::metres).toList());
    }
}
