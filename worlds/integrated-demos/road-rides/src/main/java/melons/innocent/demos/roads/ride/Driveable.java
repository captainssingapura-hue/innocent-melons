package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;

import java.util.Optional;

/**
 * Whatever stands on its own wheels and is driven, on a road or off it: what it looks like, put together, its front
 * axle's middle on the ground at nought, ahead along and its right across; its sheet, which is all an engine goes by;
 * and what drives it, which is heard.
 */
interface Driveable {

    /** It put together, as it is drawn. */
    Assembled built();

    /** What it is seen in. */
    OnShow shown();

    /** What it is seen in from its driver's seat. */
    default OnShow within() {
        return shown();
    }

    /** Which kind of vehicle it is. */
    Leaf<?> kind();

    /** Its sheet of figures, which is all any engine goes by. */
    Sheet sheet();

    /** Its drivetrain, it standing and its engine idling. */
    Drive drive();

    /** What turns its wheels off the road; nothing, where only the power its sheet says does. */
    default Optional<Drivetrain> drivetrain() {
        return Optional.empty();
    }

    /** What it is heard by. */
    Voices voices();

    /** What it is steered by from two keys. */
    Steering steering();

    /** How hard whoever steers it by those lets it be pushed across, as a share of its weight. */
    double dares();

    /** Its driver's eyes in its own frame. */
    DriversEyes eyes();

    /** What its parts do as its wheels turn. */
    AtWheels wheels();

    /** How high over the ground whoever follows it looks, and from how far behind it to begin with, in centimetres. */
    double looked();

    double followed();
}
