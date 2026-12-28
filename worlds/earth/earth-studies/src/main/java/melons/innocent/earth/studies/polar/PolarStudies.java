package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Study;

import java.util.List;

/** The studies of the lands of ice, and the islands of the oceans. */
public record PolarStudies() {

    /** All of them. */
    public List<Study> all() {
        return List.of(new GreenlandAndSvalbard().study(), new EastAntarctica().study(),
                new WestAntarctica().study(), new NorthAtlanticIslands().study(),
                new SouthAtlanticIslands().study(), new SouthernIndianOceanIslands().study());
    }
}
