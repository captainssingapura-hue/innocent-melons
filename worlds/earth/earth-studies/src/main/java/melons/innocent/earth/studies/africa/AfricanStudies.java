package melons.innocent.earth.studies.africa;

import melons.innocent.earth.studies.Study;

import java.util.List;

/** The studies of Africa. */
public record AfricanStudies() {

    /** All of them. */
    public List<Study> all() {
        return List.of(new NorthwesternAfrica().study(), new NortheasternAfrica().study(), new WestAfrica().study(),
                new CentralAfrica().study(), new HornOfAfrica().study(), new EastAfrica().study(),
                new SouthernAfrica().study(), new MadagascarAndIslands().study());
    }
}
