package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

/**
 * What stands in the air flat to the way an aircraft goes and keeps it pointing that way, in metres.
 *
 * @param at    where its middle is, from the aircraft's own nought
 * @param faces which way one side of it faces, one long
 * @param area  how large that side is
 */
public record Fin(Spot at, Spot faces, double area) {

    public Fin {
        if (!(area > 0)) {
            throw new IllegalArgumentException("a fin has some size: " + area);
        }
    }
}
