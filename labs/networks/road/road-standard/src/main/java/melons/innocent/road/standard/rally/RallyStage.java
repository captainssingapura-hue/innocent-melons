package melons.innocent.road.standard.rally;

import melons.innocent.road.spec.Requirement;

/**
 * The classes of rally stage the rally standard knows, by what they are surfaced with. A rally stage is a road: one car
 * wide, closed to everyone else while it is driven, one way and as fast as whoever drives it dares.
 *
 * @param surface what it is surfaced with
 */
public record RallyStage(Surface surface) implements Requirement {

    /** What a stage is surfaced with. */
    public enum Surface { GRAVEL }

    public RallyStage {
        if (surface == null) {
            throw new IllegalArgumentException("a stage is of some surface");
        }
    }
}
