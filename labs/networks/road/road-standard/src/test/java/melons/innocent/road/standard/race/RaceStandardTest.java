package melons.innocent.road.standard.race;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Year;
import java.util.List;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.rally.RallyStage;
import melons.innocent.road.standard.rally.RallyStandard;
import org.junit.jupiter.api.Test;

/** The standard race tracks are built to: beside the others, and with room for bends as steep as it allows. */
class RaceStandardTest {

    private final RaceStandard race = new RaceStandard();

    @Test
    void itStandsBesideTheOthersAndAnswersForItsOwnClasses() {
        final Standards standards = new Standards(List.of(new CommonStandard(), new RallyStandard(), race));
        final Governed governed = new Governed(CommonStandard.ANYONE, Year.of(2026));
        for (final RaceTrack asked : race.every()) {
            assertEquals(race.rules(asked), standards.rules(asked, governed).orElseThrow());
        }
        assertEquals(new RallyStandard().rules(new RallyStage(RallyStage.Surface.GRAVEL)), standards.rules(
                new RallyStage(RallyStage.Surface.GRAVEL), governed).orElseThrow());
    }

    @Test
    void aBendAsSteepAsItAllowsStandsOnEarth() {
        for (final RaceTrack asked : race.every()) {
            final double wide = race.ways() * race.way() + 2 * race.shoulder();
            assertEquals(wide, race.wide());
            assertTrue(race.rules(asked).limits().bank().or(0.0) > wide * race.rules(asked).falls().banking() / 100);
        }
    }

    @Test
    void aCircuitsBendsMayBeFarTighterThanAStreetsAtTheSameSpeed() {
        final Rules circuit = race.rules(new RaceTrack(RaceTrack.Shape.CIRCUIT));
        final Rules street = new CommonStandard().rules(new CommonRoad.Street(CommonRoad.Role.ACCESS,
                CommonRoad.Street.Speed.KMH_40));
        final double tightest = circuit.motion().tightest(circuit.falls().camber());
        assertEquals(1_300, tightest, 50);
        assertTrue(tightest < street.motion().tightest(street.falls().banking()) / 3, "as tight as " + tightest);
    }
}
