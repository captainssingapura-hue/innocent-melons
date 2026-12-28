package melons.innocent.core.vehicles;

/**
 * How a vehicle on wheels in one line leans, in radians and seconds, as the engine for one has it.
 *
 * @param quick   how quickly it leans at a standstill, its natural frequency
 * @param halved  the speed at which it leans half as quickly
 * @param damped  how well its leaning is damped
 * @param fastest how fast it may lean, a second
 * @param slewed  how fast what its rider asks may change, a second
 * @param most    how far it may lean before something touches the ground
 * @param braked  how much braking full on slows its leaning, as a share
 * @param shown   how many times its balance it is drawn leaning
 */
public record Leaning(double quick, double halved, double damped, double fastest, double slewed, double most,
                      double braked, double shown) {
}
