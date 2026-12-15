package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

/**
 * A thing in free fall: where its feet are, and how it is going, every way, in centimetres a second. It is on
 * nothing; nothing bears it and nothing drives it.
 *
 * @param feet  where its feet are
 * @param going how it is going: across, up and along
 */
public record Fell(Spot feet, Spot going) {
}
