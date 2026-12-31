package melons.innocent.demos.roads.ride;

import melons.innocent.parts.panels.DashboardSheet;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.offroad.Build;
import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.core.offroad.FromSheet;
import melons.innocent.core.offroad.Rough;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;

import java.util.Optional;

/**
 * Whatever stands on its own wheels and is driven, on a road or off it: what it looks like, put together, its front
 * axle's middle on the ground at nought, ahead along and its right across; its sheet, which is all an engine goes by;
 * and what drives it, which is heard.
 */
interface Driveable extends OnItsWheels {

    /** What it is seen in from its driver's seat. */
    default OnShow within() {
        return shown();
    }

    /** What it is seen in with nobody in it. */
    default OnShow empty() {
        return shown();
    }

    /** Where it is stood to set off from, nearest {@code at}: at a strip's end, of an aeroplane that is parked. */
    default Optional<Frame> lines(final Spot at) {
        return Optional.empty();
    }

    /** What it draws; nothing, of most. */
    default Optional<Trailing> trailing() {
        return Optional.empty();
    }

    /** It standing as {@code set}, to be moved by the engine for its sort: on its wheels, unless it says otherwise. */
    default Underway underway(final Rough set) {
        return new Rolled(this, set);
    }

    /** What it is set down by: on its wheels, wherever those have room. */
    default Build stands() {
        return new FromSheet(sheet()).build();
    }

    /** How far to every side of its middle it needs the sky open over it, in metres: only what goes straight up does.
     * */
    default double open() {
        return 0;
    }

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

    /** How high over the ground whoever follows it looks, and from how far behind it to begin with, in centimetres. */
    double looked();

    double followed();

    /** Whether something can be hung under it. */
    default boolean hooks() {
        return false;
    }

    /** What is before whoever drives it, worked while the run stands still: nothing, of most yet. */
    default Optional<DashboardSheet> dashboard() {
        return Optional.empty();
    }
}
