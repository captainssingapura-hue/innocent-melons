package melons.innocent.extended.seats;

/**
 * What a car's front seat is bolted down to: two members across the floor, in centimetres in the car's own frame.
 *
 * @param top   how high their tops are
 * @param back  where along the one behind is
 * @param front and the one ahead
 */
public record CarSeatRoom(double top, double back, double front) {
}
