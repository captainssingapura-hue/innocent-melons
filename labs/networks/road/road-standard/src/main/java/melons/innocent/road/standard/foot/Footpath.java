package melons.innocent.road.standard.foot;

import melons.innocent.road.spec.Requirement;

/**
 * The classes of footpath the footpath standard knows, by what they are surfaced with. A footpath is a road that
 * nobody drives: whoever is on it walks, either way, and it climbs as steeply as people climb.
 *
 * @param surface what it is surfaced with
 */
public record Footpath(Surface surface) implements Requirement {

    /** What a footpath is surfaced with. */
    public enum Surface { GRAVEL }

    public Footpath {
        if (surface == null) {
            throw new IllegalArgumentException("a footpath is of some surface");
        }
    }
}
