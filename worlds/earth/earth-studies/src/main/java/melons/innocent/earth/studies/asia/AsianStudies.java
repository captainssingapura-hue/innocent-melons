package melons.innocent.earth.studies.asia;

import melons.innocent.earth.studies.Study;

import java.util.List;

/** The studies of Asia, but for those made before there was a package for it. */
public record AsianStudies() {

    /** All of them. */
    public List<Study> all() {
        return List.of(new SouthAsia().study(), new IranAndAfghanistan().study(), new Arabia().study(),
                new AnatoliaAndCaucasus().study());
    }
}
