package melons.innocent.lifts.spec;

/**
 * The opening of a car and of each of its landings, in centimetres.
 *
 * @param middle how far across the middle of the car it is
 * @param wide   how wide
 * @param high   how high
 * @param doors  how its doors open
 */
public record Doorway(double middle, double wide, double high, Doors doors) {
}
