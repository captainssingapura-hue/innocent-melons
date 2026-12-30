package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.free.Bulk;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Flown;

/**
 * All the engine goes by of an aircraft, worked out once from its sheet ({@link FromSheet}): in metres, kilograms,
 * newtons and seconds.
 *
 * @param mass    how heavy it is
 * @param middle  where its middle of mass is from its own nought, which is on the ground under its middle
 * @param turning how hard it is to turn about its middle: about the way across, the way up and the way along
 * @param bulk    what of it comes to things
 * @param fans    its rotors, each from its middle of mass
 * @param shares  how what is wanted of it is shared among them
 * @param flown   how it is flown
 * @param watts   how much power there is for its motors
 * @param hovers  how much power its rotors take standing in the air, for each newton to the power of one and a half
 * @param drag    its drag area, in square metres
 * @param reach   how far from its middle anything of it reaches
 */
public record Craft(double mass, Spot middle, Spot turning, Bulk bulk, List<Fan> fans, List<Share> shares, Flown flown,
                    double watts, double hovers, double drag, double reach) {

    /** The density of the air, in kilograms a cubic metre. */
    static final double AIR = 1.2;

    public Craft {
        fans = List.copyOf(fans);
        shares = List.copyOf(shares);
    }

    /** How hard its rotors lift with so much power, standing in the air: going along they need less for it. */
    double sustains(final double power) {
        return Math.pow(Math.max(0, power) / hovers, 2.0 / 3);
    }

    /** What the air does to the rotor numbered {@code which}. */
    Disc disc(final int which) {
        final Fan fan = fans.get(which);
        return new Disc(new Blades(fan.reach(), fan.blade(), fan.pitch()), AIR);
    }
}
