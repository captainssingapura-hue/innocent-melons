package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.belts.BeltLayout;
import melons.innocent.extended.belts.OnTheFront;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Spinning;

/**
 * What a belt on an engine's front runs round, as it turns: each as much faster than the crank's pulley as it is
 * smaller, and the other way where the belt's back is on it. The crank's top goes to the vehicle's left.
 *
 * @param engine the engine, where it is
 * @param layout where the belt runs
 */
record BeltTurning(EngineInFrame engine, BeltLayout layout) {

    /** The part called {@code name}, which is {@code what} of it. */
    Spinning of(final String name, final BeltLayout.What what) {
        return new Spinning(name, about(what), TurningParts.CRANK, layout.faster(layout.of(what)));
    }

    /** What {@code what} turns about. */
    Hinge about(final BeltLayout.What what) {
        final BeltLayout.Turned turned = layout.of(what);
        return new Hinge(engine.ahead().at(new Vec3(turned.at().u(), turned.at().v(), layout.ahead())),
                engine.ahead().way(OnTheFront.AHEAD));
    }
}
