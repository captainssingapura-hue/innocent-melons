package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Where in a stack of tiles a tile is: in which column, counted across from the map's least edge; in which row, counted
 * along; and in which layer, the one whose bottom is where height is nothing being layer nothing.
 */
public record TileAt(int column, int row, int layer) implements Scalar {

    @Override
    public String toString() {
        return "tile " + column + " " + row + " " + layer;
    }
}
