package melons.innocent.beijing.drive;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Network;
import melons.innocent.road.tiles.Furnishing;
import melons.innocent.road.tiles.Roads;


/** What is built of Beijing's roads, as it is kept, laid out for tiles to be made of. */
record Kept() implements StatelessFunctionalObject {

    /** The 2nd Ring and the streets that cross it. */
    Roads roads() {
        return roads(new Rings().raised());
    }

    /** The 2nd Ring and Chang'an Avenue, joined. */
    Roads city() {
        return roads(new Rings().joined());
    }

    /** Chaoyangmen's roundabout over the ring, by itself. */
    Roads chaoyangmen() {
        return roads(new Rings().chaoyangmen());
    }

    private Roads roads(final Network network) {
        final BeijingDefaults beijing = new BeijingDefaults();
        return new Roads(new Layout(network, beijing.standards()), new Furnishing(beijing.barriers(),
                new Furnishing().linings(), beijing.paddings()));
    }
}
