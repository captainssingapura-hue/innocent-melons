package melons.innocent.core.vehicles;

/**
 * A rotor kept turning at one speed, which lifts more or less by how far its blades are turned up. In radians and
 * seconds.
 *
 * @param fan   what it is, its blades standing as they do at their least
 * @param most  how far they are turned up at the most
 * @param turns how fast it is kept turning, a second
 */
public record Feathered(Fan fan, double most, double turns) {

    public Feathered {
        if (!(most > fan.pitch() && turns > 0)) {
            throw new IllegalArgumentException("its blades can be turned up, and it turns: " + most + ", " + turns);
        }
    }
}
