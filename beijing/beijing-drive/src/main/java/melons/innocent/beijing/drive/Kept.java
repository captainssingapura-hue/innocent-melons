package melons.innocent.beijing.drive;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Layout;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.tiles.Roads;

import java.util.List;

/** The 2nd Ring and the streets that cross it, kept with their heights, laid out for tiles to be made of. */
record Kept() implements StatelessFunctionalObject {

    Roads roads() {
        return new Roads(new Layout(new Rings().raised(), new Standards(List.of(new CommonStandard()))));
    }
}
