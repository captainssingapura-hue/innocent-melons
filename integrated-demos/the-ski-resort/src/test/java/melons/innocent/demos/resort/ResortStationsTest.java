package melons.innocent.demos.resort;

import melons.innocent.grounds.real.MappedPistes;
import melons.innocent.road.runs.Area;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** The halls suggested for the resort's lifts: passed over where the views or the mapped lifts are not kept. */
class ResortStationsTest {

    @Test
    void halfTheGondolasAndChairliftsEndsAndMoreHaveAHallSuggestedOfABuildingsSize() throws IOException {
        final ResortOpen resort = new ResortOpen();
        Assumptions.assumeTrue(resort.had() && new MappedPistes(resort.place()).had());
        final List<Area> suggested = new ResortStations(resort).suggested();
        assertTrue(suggested.size() >= 6 && suggested.size() <= 12, "suggested: " + suggested.size());
        for (final Area one : suggested) {
            final double ground = one.squareMetres(resort.place().northward(), resort.place().eastward());
            assertTrue(ground > 60 && ground < 1_800, one.name() + ": " + ground + " m2");
        }
    }
}
