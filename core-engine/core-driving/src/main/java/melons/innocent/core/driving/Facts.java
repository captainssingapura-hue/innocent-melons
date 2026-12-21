package melons.innocent.core.driving;

import melons.innocent.core.rest.Gravity;

/**
 * The world's facts at a machine, handed to its engine with it and never an engine's own figures: how hard the world
 * pulls, and what the ground under the machine is made of. An engine that does not yet go by the ground passes it on.
 *
 * @param gravity how hard the world pulls
 * @param ground  what the ground under it is made of, by its name
 */
public record Facts(Gravity gravity, String ground) {

    public Facts {
        if (ground == null || ground.isBlank()) {
            throw new IllegalArgumentException("a machine stands on something");
        }
    }

    /** On the Earth, on asphalt. */
    public Facts() {
        this(new Gravity(), "asphalt");
    }
}
