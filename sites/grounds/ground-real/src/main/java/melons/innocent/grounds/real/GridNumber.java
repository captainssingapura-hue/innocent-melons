package melons.innocent.grounds.real;

import java.util.Optional;

/**
 * The number a grid is known by the world over, and the grid it is, as far as that is known here: Britain's, and the
 * northern zones of the Universal Transverse Mercator as Europe and as the whole Earth number them.
 */
record GridNumber(int number) {

    private static final int BRITAIN = 27_700;
    /** What the zones are numbered from. */
    private static final int EUROPE = 25_800;
    private static final int WORLD = 32_600;
    private static final int ZONES = 60;

    Optional<Grid> grid() {
        if (number == BRITAIN) {
            return Optional.of(new BritishGrid());
        }
        final int zone = number - (number < WORLD ? EUROPE : WORLD);
        return zone >= 1 && zone <= ZONES ? Optional.of(new Utm(zone)) : Optional.empty();
    }
}
