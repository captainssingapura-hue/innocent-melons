package melons.innocent.earth.climates;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.regions.Cells;
import melons.innocent.earth.regions.OnLand;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Study;
import melons.innocent.grounds.climate.Climate;
import melons.innocent.grounds.climate.Leaves;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Months;
import melons.innocent.grounds.climate.Working;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A made-up region of two degrees each way in a study of four, the ground rising from west to east. */
class GlobeClimatesTest {

    private record Rising(boolean known) implements Relief {

        @Override
        public double metres(final double north, final double east, final double apart) {
            return 1_000 * (east - 11);
        }

        @Override
        public int finest() {
            return 0;
        }
    }

    private final Study study = new Study("made up", "nothing", new Spot(50, 12), 400, List.of(), List.of(new Region(
            "the only one", "own", List.of(new Spot(50, 12)), "clay", new melons.innocent.earth.studies.Climate(-10, -4,
                    18, 1_200), "none", List.of(), List.of(), 0)), List.of(), List.of());

    private GlobeClimates globe(final boolean known) {
        final byte[] of = new byte[240 * 240];
        for (int row = 60; row < 180; row++) {
            Arrays.fill(of, row * 240 + 60, row * 240 + 180, (byte) 1);
        }
        return new GlobeClimates(List.of(study), new Rising(known), (one, relief) -> new OnLand(one, new Cells(52 * 60,
                10 * 60, 240, 240, of)));
    }

    @Test
    void aSpotHasItsRegionsClimateAndJanuaryGoesFromEndToEnd() {
        final Climate middle = globe(true).at(new Location(50, 12)).orElseThrow();
        assertEquals(new Climate(new Months(-7, 18), 510, new Months(100, 100)), middle);
        assertEquals(-9.4, globe(true).at(new Location(50.8, 12)).orElseThrow().warm().january(), 1e-9);
        assertEquals(-4.6, globe(true).at(new Location(49.2, 12)).orElseThrow().warm().january(), 1e-9);
    }

    @Test
    void whereThereIsNoRegionThereIsNone() {
        assertEquals(Optional.empty(), globe(true).at(new Location(51.5, 12)), "in the study and in no region");
        assertEquals(Optional.empty(), globe(true).at(new Location(0, -100)), "in no study");
        assertEquals(Optional.empty(), globe(false).at(new Location(50, 12)), "on an Earth not measured");
    }

    @Test
    void theGraphIsToldIt() {
        final var working = new Working(globe(true).here());
        final var there = working.of(new Leaves(new Location(50, 12)));
        assertEquals(globe(true).at(new Location(50, 12)), there.value(working.ask(working.here().climate()),
                Climate.class));
        assertTrue(there.why(working.ask(working.here().climate())).contains("by the globe's region there"));
        assertEquals(1, working.of(new Leaves(new Location(0, -100))).problems().size());
    }
}
