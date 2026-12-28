package melons.innocent.core.vehicles;

/**
 * Where a vehicle is joined to another, in metres.
 *
 * @param behind how far behind its own nought
 * @param up     how high
 * @param draws  whether it draws the other by it; else it is drawn
 */
public record Hitch(double behind, double up, boolean draws) {
}
