package melons.innocent.demos.town;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.taxonomy.Leaf;

/**
 * A building as it may be stood in the town, once or many times.
 *
 * @param name      what it is called
 * @param thing     what it is, in the tree of what is made
 * @param structure it built
 */
record Design(String name, Leaf<?> thing, Structure structure) {
}
