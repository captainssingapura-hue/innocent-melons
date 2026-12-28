package melons.innocent.earth.cities;

import melons.innocent.earth.globe.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Cities are in the order they count in, and the nearest is found, over the line where the days begin too. */
class CitiesTest {

    private static final City LARGE = new City("Large", City.Kind.TOWN, 3_000_000, new Spot(10, 20.5));
    private static final City CAPITAL = new City("Capital", City.Kind.CAPITAL, 1_000_000, new Spot(10, 21));
    private static final City SMALL = new City("Small", City.Kind.TOWN, 5_000, new Spot(10.1, 20.5));
    private static final City EAST = new City("East", City.Kind.TOWN, 5_000, new Spot(65, 179.95));
    private static final City UNCOUNTED = new City("Uncounted", City.Kind.CAPITAL, 0, new Spot(-10, 20));

    private final Cities cities = new Cities(List.of(SMALL, UNCOUNTED, LARGE, EAST, CAPITAL));

    @Test
    void aCapitalCountsForMoreThanItsPeople() {
        assertEquals(List.of(CAPITAL, LARGE, UNCOUNTED, SMALL, EAST), cities.all());
    }

    @Test
    void theNearestIsFoundOfThoseThatCountForEnough() {
        final Spot by = new Spot(10.08, 20.5);
        assertEquals(Optional.of(SMALL), cities.near(by, 20, 0));
        assertEquals(Optional.of(LARGE), cities.near(by, 20, 100_000));
        assertEquals(Optional.empty(), cities.near(by, 5, 100_000));
    }

    @Test
    void theLineWhereTheDaysBeginIsNoBorder() {
        assertEquals(Optional.of(EAST), cities.near(new Spot(65, -179.95), 20, 0));
    }
}
