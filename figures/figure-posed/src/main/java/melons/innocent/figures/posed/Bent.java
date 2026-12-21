package melons.innocent.figures.posed;

/**
 * How a limb of two bones is held to reach a place, as the Life unit's rig turns its root joint and bends its
 * middle one: its root turned so far sideways, so far forward and so far about its own length, and its middle
 * joint bent so far, in degrees; and how far short of the place its end came, in centimetres: nothing, where it
 * reached it.
 *
 * @param sideways how far the root is turned out to the side
 * @param forward  how far forward
 * @param rotation how far about the first bone's own length
 * @param bend     how far the middle joint is bent
 * @param missed   how far short its end came of the place, the limb being too short or too long for it
 */
public record Bent(double sideways, double forward, double rotation, double bend, double missed) {
}
