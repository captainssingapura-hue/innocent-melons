package melons.innocent.road.standard.rally;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Year;
import java.util.List;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.ski.SkiStandard;
import org.junit.jupiter.api.Test;

/** The standard rally stages are built to: beside the others, and answering for every class of stage it knows. */
class RallyStandardTest {

    private final RallyStandard rally = new RallyStandard();

    @Test
    void itStandsBesideTheOthersAndAnswersForItsOwnClasses() {
        final Standards standards = new Standards(List.of(new CommonStandard(), new SkiStandard(), rally));
        final Governed governed = new Governed(CommonStandard.ANYONE, Year.of(2026));
        for (final RallyStage asked : rally.every()) {
            assertEquals(rally.rules(asked), standards.rules(asked, governed).orElseThrow());
        }
    }

    @Test
    void aGravelStageIsOfGravelAndHasRoomForItsBanks() {
        final Rules rules = rally.rules(new RallyStage(RallyStage.Surface.GRAVEL));
        assertEquals("gravel", rules.built().driven().layers().getFirst().of());
        assertTrue(rules.limits().land().or(0.0) > rally.way() + 2 * rally.shoulder());
    }
}
