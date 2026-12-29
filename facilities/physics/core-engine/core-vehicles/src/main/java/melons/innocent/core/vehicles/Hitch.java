package melons.innocent.core.vehicles;

/**
 * Where a vehicle is joined to another, in metres.
 *
 * @param behind how far behind its own nought
 * @param up     how high
 * @param draws  whether it draws the other by it; else it is drawn
 * @param sort   what the two are joined by
 */
public record Hitch(double behind, double up, boolean draws, Sort sort) {

    /** What the one is joined to the other by. */
    public enum Sort {
        /** A plate the other lies on, a pin of its own through it: it turns on that and rocks to and fro, no more. */
        PLATE,
        /** An eye over a hook or a ball: it goes every way. */
        EYE
    }
}
