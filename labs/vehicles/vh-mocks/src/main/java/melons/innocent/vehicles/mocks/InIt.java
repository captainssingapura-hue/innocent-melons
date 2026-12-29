package melons.innocent.vehicles.mocks;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.powertrain.mocks.MockUnit;
import melons.innocent.powertrain.mocks.UsualUnit;

/**
 * The engine in a vehicle there is no made one for yet, with its gears, and where in the vehicle it sits.
 *
 * @param usual which engine and gears
 * @param at    where the engine's middle is, in metres from the vehicle's nought
 */
public record InIt(UsualUnit usual, Spot at) {

    /** The two, as their sheets say. */
    public MockUnit unit() {
        return usual.unit();
    }

    /** What it adds to where the vehicle's weight is. */
    Lump lump() {
        return new Lump("engine", unit().engine().mass(), at);
    }
}
