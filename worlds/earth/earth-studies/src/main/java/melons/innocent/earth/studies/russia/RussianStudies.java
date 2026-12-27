package melons.innocent.earth.studies.russia;

import melons.innocent.earth.studies.Study;

import java.util.List;

/** The studies of Russia beyond the plain. */
public record RussianStudies() {

    /** All of them. */
    public List<Study> all() {
        return List.of(new WestSiberia().study(), new CentralSiberia().study(), new NortheasternSiberia().study(),
                new BaikalAndAmur().study());
    }
}
