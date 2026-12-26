package melons.innocent.grounds.roads;

import melons.innocent.core.faces.Sheet;
import melons.innocent.grounds.core.Cast;

import java.util.List;

/** What stands beyond an edge of a part of a road, as it is met and as it is seen. */
interface Guarding {

    /** It as solid pieces, those beside each piece of the pavement together. */
    List<List<Cast>> casts();

    Sheet faces();
}
