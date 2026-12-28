package melons.innocent.powertrain.petrol.front;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.OnTheFront;

/**
 * What a belt on an engine's front runs round, as it turns: each as much faster than the crank's pulley as it is
 * smaller, and the other way where the belt's back is on it. The crank's top goes to the vehicle's left.
 *
 * @param ahead  what carries them to the engine's front
 * @param layout where the belt runs
 * @param with   what they turn with, the crank, as whoever turns them calls that
 */
record BeltTurning(Carrying ahead, BeltLayout layout, String with) {

    /** The part called {@code name}, which is {@code what} of it. */
    Spinning of(final String name, final BeltLayout.What what) {
        return new Spinning(name, about(what), with, layout.faster(layout.of(what)));
    }

    /** What {@code what} turns about. */
    Hinge about(final BeltLayout.What what) {
        final BeltLayout.Turned turned = layout.of(what);
        return new Hinge(ahead.at(new Vec3(turned.at().u(), turned.at().v(), layout.ahead())),
                ahead.way(OnTheFront.AHEAD));
    }
}
