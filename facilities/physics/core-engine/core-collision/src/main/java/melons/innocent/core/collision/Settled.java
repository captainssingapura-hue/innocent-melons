package melons.innocent.core.collision;

import java.util.List;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;

/**
 * What came of a tick for a thing that went about: where it is, how it goes on from there, and what it met. Its own
 * engine puts its step right by this; where it met nothing, that step stands.
 *
 * @param at      how it stands
 * @param goes    how fast it goes on, and which way, in centimetres a second
 * @param turning how fast it goes on turning about the upright, in radians a second, to the right as it is more
 * @param met     what it touched, in the order it did
 */
public record Settled(Frame at, Spot goes, double turning, List<Contact> met) {

    public Settled {
        met = List.copyOf(met);
    }
}
