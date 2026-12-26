package melons.innocent.singapore.drive;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Layout;
import melons.innocent.road.tiles.Furnishing;
import melons.innocent.road.tiles.Roads;
import melons.innocent.singapore.roads.RoadText;
import melons.innocent.singapore.roads.SingaporeDefaults;
import melons.innocent.singapore.roads.StatedText;

/**
 * The expressways done so far, all of each, as they are kept with their heights, laid out for tiles to be made of.
 * Their banking is left in the specification, which eases their bends by it, though they are drawn and driven level
 * across.
 */
record Kept() implements StatelessFunctionalObject {

    Roads roads() {
        return new Roads(new Layout(new RoadText().raised(), new SingaporeDefaults().standards()),
                new Furnishing(new StatedText().linings(), new SingaporeDefaults().paddings()));
    }
}
