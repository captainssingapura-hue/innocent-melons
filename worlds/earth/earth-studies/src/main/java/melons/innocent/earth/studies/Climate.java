package melons.innocent.earth.studies;

/**
 * How warm and how wet a region is on its lower ground, roughly.
 *
 * @param north a January's mean at its northern end, in degrees Celsius
 * @param south a January's mean at its southern end
 * @param july  a July's mean
 * @param rain  what falls in a year, in millimetres
 */
public record Climate(double north, double south, double july, int rain) {
}
