package melons.innocent.earth.studies;

import melons.innocent.earth.studies.africa.AfricanStudies;
import melons.innocent.earth.studies.america.AmericanStudies;
import melons.innocent.earth.studies.asia.AsianStudies;
import melons.innocent.earth.studies.europe.EuropeanStudies;
import melons.innocent.earth.studies.polar.PolarStudies;
import melons.innocent.earth.studies.russia.RussianStudies;

import java.util.List;

/** Every study there is of the Earth, by its parts: one more is one more here, or in the list of its part. */
public record Studies() {

    /** All of them. */
    public List<Study> all() {
        return parts().stream().flatMap(part -> part.studies().stream()).toList();
    }

    /** Them by the parts of the Earth they are of. */
    public List<Part> parts() {
        return List.of(new Part("East and central Asia, Australia and the Pacific", east()),
                new Part("South and west Asia", new AsianStudies().all()),
                new Part("Europe", new EuropeanStudies().all()),
                new Part("Russia beyond the plain", new RussianStudies().all()),
                new Part("Africa", new AfricanStudies().all()),
                new Part("The Americas", new AmericanStudies().all()),
                new Part("The lands of ice and the ocean islands", new PolarStudies().all()));
    }

    private List<Study> east() {
        return List.of(new China().study(), new Korea().study(), new Japan().study(),
                new MainlandSoutheastAsia().study(), new SundaIslands().study(), new Philippines().study(),
                new Australia().study(), new NewZealand().study(), new NewGuinea().study(),
                new PacificIslands().study(), new Mongolia().study(), new CentralAsia().study());
    }
}
