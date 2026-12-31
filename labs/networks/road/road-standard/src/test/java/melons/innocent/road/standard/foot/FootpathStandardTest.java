package melons.innocent.road.standard.foot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Year;
import java.util.List;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.rally.RallyStandard;
import org.junit.jupiter.api.Test;

/** The standard footpaths are built to: beside the others, and answering for every class of footpath it knows. */
class FootpathStandardTest {

    private final FootpathStandard foot = new FootpathStandard();

    @Test
    void itStandsBesideTheOthersAndAnswersForItsOwnClasses() {
        final Standards standards = new Standards(List.of(new CommonStandard(), new RallyStandard(), foot));
        final Governed governed = new Governed(CommonStandard.ANYONE, Year.of(2026));
        for (final Footpath asked : foot.every()) {
            assertEquals(foot.rules(asked), standards.rules(asked, governed).orElseThrow());
        }
    }

    @Test
    void itTurnsOnTheSpotAndHasStepsBeforeItIsAsSteepAsItMayBe() {
        final Rules rules = foot.rules(new Footpath(Footpath.Surface.GRAVEL));
        assertTrue(rules.motion().tightest(0) < foot.way(), "somebody walking turns within its width");
        assertTrue(foot.stepped() < rules.falls().steepest(), "steps before it is as steep as it may be");
    }
}
