package melons.innocent.earth.studies.europe;

import melons.innocent.earth.studies.Study;

import java.util.List;

/** The studies of Europe. */
public record EuropeanStudies() {

    /** All of them. */
    public List<Study> all() {
        return List.of(new NordicLands().study(), new BritainAndIreland().study(), new CentralEurope().study(),
                new WesternMediterranean().study(), new SoutheasternEurope().study(),
                new RussianPlainAndUral().study());
    }
}
