package melons.innocent.singapore.drive;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Layout;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.tiles.Roads;
import melons.innocent.singapore.roads.RoadText;

import java.util.List;

/**
 * The expressways done so far, all of each, as they are kept with their heights, laid out for tiles to be made of.
 * Their banking is left in the specification, which eases their bends by it, though they are drawn and driven level
 * across.
 */
record Kept() implements StatelessFunctionalObject {

    Roads roads() {
        return new Roads(new Layout(new RoadText().raised(), new Standards(List.of(new CommonStandard()))));
    }
}
