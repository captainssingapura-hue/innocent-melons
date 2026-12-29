package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

/**
 * One thing in a vehicle that is heavy for its size, such as its engine: how heavy that is, and where. The further it
 * is from the vehicle's middle of mass, the harder the vehicle is to turn. It is part of the vehicle's weight already,
 * and moves the middle of that nowhere.
 *
 * @param name what it is
 * @param mass how heavy it is, in kilograms
 * @param at   where its own middle is, in metres from the vehicle's nought: right across, up, and ahead along
 */
public record Lump(String name, double mass, Spot at) {

    public Lump {
        if (!(mass > 0)) {
            throw new IllegalArgumentException(name + " weighs something: " + mass);
        }
    }
}
