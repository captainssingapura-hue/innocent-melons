package melons.innocent.core.mechanism;

/**
 * What drives a carriage, and holds it.
 *
 * @param push    how hard it can push or hold, in newtons
 * @param fastest how fast it lets it go, in centimetres a second
 * @param gathers how quickly it lets it gather speed and lose it, for whoever is in it, in centimetres a second each
 *                second
 */
public record Drive(double push, double fastest, double gathers) {

    public Drive {
        if (!(push > 0) || !(fastest > 0) || !(gathers > 0)) {
            throw new IllegalArgumentException("a drive that drives: " + push + ", " + fastest + ", " + gathers);
        }
    }
}
