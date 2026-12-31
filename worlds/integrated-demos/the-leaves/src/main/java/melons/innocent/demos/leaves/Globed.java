package melons.innocent.demos.leaves;

import melons.innocent.earth.climates.GlobeClimates;
import melons.innocent.grounds.climate.Climate;
import melons.innocent.grounds.climate.Here;
import melons.innocent.grounds.climate.Leaves;
import melons.innocent.grounds.climate.Perhaps;
import melons.innocent.grounds.climate.Working;
import melons.innocent.grounds.leaves.KnownClimate;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NaturalLand;

/** The leaves of a land with the climate the globe has where it is, worked out from its location. */
record Globed(LandLeaves land) {

    LandLeaves leaves() {
        final Here here = new GlobeClimates().here();
        final Working working = new Working(here);
        final Perhaps found = working.of(new Leaves(land.location())).value(working.ask(here.byGlobe()), Perhaps.class)
                .orElseGet(Perhaps::new);
        return land.with(new NaturalLand().climate(), new KnownClimate(found.value().map(Climate.class::cast)));
    }
}
