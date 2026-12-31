package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.PlantedArea;
import melons.innocent.grounds.leaves.PlantedAreas;

/**
 * Where the trees of a place are oil palms that somebody planted. The land-cover map has a plantation as trees like any
 * other; the map its ways are read from has the outlines of some, and by those it goes here. Those it has not are taken
 * for woods.
 */
final class Plantations {

    private final Squares squares;

    Plantations(final Place place, final PlantedAreas planted) {
        this.squares = new Squares(place);
        planted.all().stream().filter(area -> area.with() == PlantedArea.Planting.OIL_PALMS).forEach(area -> squares
                .filled(area.round(), 1));
    }

    /** Whether a tree at a spot is one of theirs. */
    boolean at(final double north, final double east) {
        return squares.at(north, east) == 1;
    }
}
