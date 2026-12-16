package melons.innocent.lifts.spec;

/**
 * What moves a car, in kilograms, newtons, centimetres and seconds.
 *
 * @param empty   how heavy the car is
 * @param rated   how much may be in it
 * @param counter how heavy the weight is that hangs against it
 * @param push    how hard its motor can pull
 * @param speed   how fast it goes
 * @param gathers how quickly it gathers speed and loses it, for the comfort of whoever is in it
 * @param eases   how quickly that itself changes
 */
public record Works(double empty, double rated, double counter, double push, double speed, double gathers,
                    double eases) {
}
