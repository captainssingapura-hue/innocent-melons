package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.free.Body;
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
 * @param by      how those move it
 * @param flown   how it is flown
 * @param nimble  how quickly it follows what is asked of it
 * @param watts   how much power there is for its rotors at the most
 * @param drag    its drag area, in square metres
 * @param reach   how far from its middle anything of it reaches
 */
public record Craft(double mass, Spot middle, Spot turning, Bulk bulk, List<Fan> fans, MovedBy by, Flown flown,
                    Nimble nimble, double watts, double drag, double reach) {

    /** The density of the air, in kilograms a cubic metre. */
    static final double AIR = 1.2;

    public Craft {
        fans = List.copyOf(fans);
    }

    /** Its rotors as it is set down: standing, or, kept at one speed, turning at that and ready to go. */
    public List<Spin> set() {
        return switch (by) {
            case MovedBy.Speeds speeds -> fans.stream().map(fan -> new Spin()).toList();
            case MovedBy.Tilting tilting -> List.of(new Spin(tilting.main().turns(), 0, 0), new Spin(tilting.tail()
                    .turns(), 0, 0));
            case MovedBy.Paired paired -> List.of(new Spin(paired.front().turns(), 0, 0), new Spin(paired.rear()
                    .turns(), 0, 0));
        };
    }

    /** What moves it, for a tick: it going as {@code body} does, its rotors as {@code spins}. */
    Lifting lifting(final Body body, final List<Spin> spins, final double high, final double pull) {
        return switch (by) {
            case MovedBy.Speeds speeds -> new Several(this, speeds, spins);
            case MovedBy.Tilting tilting -> new MainAndTail(this, tilting, spins, high, pull).going(body);
            case MovedBy.Paired paired -> new Tandem(this, paired, spins, high, pull).going(body);
        };
    }

    /** Whether it can be left to stand and not be worked out: not with its rotors to be kept turning. */
    boolean rests(final Supply supply) {
        return by instanceof MovedBy.Speeds || supply.steady() <= 0;
    }

    /** What the air does to the rotor numbered {@code which}. */
    Disc disc(final int which) {
        final Fan fan = fans.get(which);
        return new Disc(new Blades(fan.reach(), fan.blade(), fan.pitch()), AIR);
    }
}
