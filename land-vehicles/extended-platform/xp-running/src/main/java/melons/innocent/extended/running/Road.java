package melons.innocent.extended.running;

/**
 * What a vehicle's driven wheels have to move: the vehicle against the road and the air, or no more than themselves.
 *
 * @param mass  how heavy it is, in kilograms
 * @param air   how much air it pushes, in square metres: its drag's share of its front
 * @param rolls what holds its wheels back rolling, in newtons
 * @param holds how hard they can push before they slip, in newtons
 */
public record Road(double mass, double air, double rolls, double holds) {

    /** Half the air's weight, in kilograms to the cubic metre. */
    private static final double HALF_AIR = 0.6;

    public Road {
        if (!(mass > 0 && air >= 0 && rolls >= 0 && holds >= 0)) {
            throw new IllegalArgumentException("something to move: " + mass);
        }
    }

    /** How hard the air pushes back at {@code speed}, in newtons; the other way going backward. */
    public double air(final double speed) {
        return HALF_AIR * air * speed * Math.abs(speed);
    }

    /** All that holds it back, going steadily ahead at {@code speed}. */
    public double against(final double speed) {
        return air(speed) + rolls;
    }
}
