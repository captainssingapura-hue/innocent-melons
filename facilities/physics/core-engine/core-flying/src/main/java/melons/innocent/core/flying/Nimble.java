package melons.innocent.core.flying;

/**
 * How quickly an aircraft is made to follow what is asked of it: a heavy one more slowly than a light one. All a
 * second.
 *
 * @param goes  to go as fast over the ground
 * @param rises and up and down
 * @param leans to lean as it is to for that
 * @param turns to turn about as fast
 */
public record Nimble(double goes, double rises, double leans, double turns) {
}
