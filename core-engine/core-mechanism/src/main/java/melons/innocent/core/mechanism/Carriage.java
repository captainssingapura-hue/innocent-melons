package melons.innocent.core.mechanism;

/**
 * A body that goes one way only, to and fro, confined to a room as long as may be: a lift's car in its shaft, a shuttle
 * on its track. Sizes are in centimetres and weights in kilograms.
 *
 * @param length  how much of the room it takes up, the way it goes
 * @param mass    how heavy it is, empty
 * @param counter how heavy the weight is that hangs against it, if any does
 */
public record Carriage(double length, double mass, double counter) {

    public Carriage {
        if (!(length >= 0) || !(mass > 0) || !(counter >= 0)) {
            throw new IllegalArgumentException("a carriage of some length and weight: " + length + ", " + mass + ", "
                    + counter);
        }
    }
}
