package melons.innocent.core.offroad;

/**
 * What a vehicle draws, as the engine is handed it and gives it back with the vehicle.
 *
 * @param it the one behind, which may draw another
 * @param by how the two are joined
 */
public record Behind(Rough it, Coupling by) {

    /** How far round the one behind points from the way {@code ahead} does, to the right as it is more, in radians. */
    public double swung(final Rough ahead) {
        final var way = ahead.moves().turned().back().turned(it.ahead());
        return Math.atan2(way.across(), way.along());
    }
}
