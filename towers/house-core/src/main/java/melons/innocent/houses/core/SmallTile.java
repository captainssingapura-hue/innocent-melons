package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * The one tile a roof is laid of, hollow side up as a pan or hollow side down as a cover: a shallow arc of clay.
 *
 * @param wide  how wide it is across its hollow, from edge to edge
 * @param length how long it is
 * @param rise  how deep its hollow is
 * @param thick how thick the clay is
 */
public record SmallTile(double wide, double length, double rise, double thick) implements Scalar {

    public SmallTile {
        if (!(wide > 0) || !(length > 0) || !(thick > 0) || !(rise > thick) || !(rise < wide / 2)) {
            throw new IllegalArgumentException("a tile is an arc shallower than half a circle and deeper than thick");
        }
    }
}
