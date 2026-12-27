package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Study;

import java.util.List;

/** The studies of North and South America. */
public record AmericanStudies() {

    /** All of them. */
    public List<Study> all() {
        return List.of(new Alaska().study(), new WesternCanada().study(), new EasternCanada().study(),
                new ArcticCanada().study(), new WesternUnitedStates().study(), new EasternUnitedStates().study(),
                new MexicoAndCentralAmerica().study(), new CaribbeanIslands().study(),
                new NorthernAndesAndGuianas().study(), new Amazon().study(), new BrazilianHighlands().study(),
                new SouthernAndes().study(), new ChacoPampasAndPatagonia().study());
    }
}
