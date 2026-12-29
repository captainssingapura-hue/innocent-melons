package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.vehicles.Sheet;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;

/**
 * Whatever stands on its own wheels, driven or drawn: what it looks like, put together, its own nought on the ground,
 * ahead along and its right across; and its sheet, which is all an engine goes by.
 */
interface OnItsWheels {

    /** It put together, as it is drawn. */
    Assembled built();

    /** What it is seen in. */
    OnShow shown();

    /** Which kind of vehicle it is. */
    Leaf<?> kind();

    /** Its sheet of figures, which is all any engine goes by. */
    Sheet sheet();

    /** What its parts do as its wheels turn. */
    AtWheels wheels();
}
