package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** How far a tower reaches over the ground: so many bays across and along, each so wide, in centimetres. */
public record Footprint(int across, int along, double bay) implements Scalar {

    public Footprint {
        if (across < 2 || along < 2 || !(bay >= 300)) {
            throw new IllegalArgumentException("two bays each way at least, each three metres or more");
        }
    }
}
