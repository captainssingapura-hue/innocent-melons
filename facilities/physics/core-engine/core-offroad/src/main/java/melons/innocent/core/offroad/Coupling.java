package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;

/**
 * How a vehicle and one it draws are joined, worked out once from their sheets ({@link Drawing}): in metres and
 * radians, each spot from the middle of mass of the one it is on.
 *
 * @param ahead  where the one that draws has what it draws by
 * @param behind where the one that is drawn has what it is drawn by, at the same spot of the world
 * @param rolls  whether the one leans without the other: not on a plate, which has it lie on the one ahead
 * @param swings how far round the one behind may swing either way, till it comes to the one ahead
 * @param rocks  how far it may rock up and down against that
 */
public record Coupling(Spot ahead, Spot behind, boolean rolls, double swings, double rocks) {
}
