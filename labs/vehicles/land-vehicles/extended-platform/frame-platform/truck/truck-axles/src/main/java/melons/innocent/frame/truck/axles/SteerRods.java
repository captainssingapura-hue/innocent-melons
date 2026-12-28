package melons.innocent.frame.truck.axles;

/**
 * What a truck's front wheels are steered by, in centimetres: the steering gear's arm hanging down beside the left
 * rail and swinging along the truck, the drag link back from it to an arm over the left wheel's carrier, and behind the
 * axle the tie rod from the one carrier to the other.
 *
 * @param pitman  how far out the ball on the steering gear's arm is
 * @param hang    how far under the gear's shaft it is
 * @param arm     how far in from the pin the ball on the left carrier's arm is
 * @param armUp   how high it is over the wheel's middle
 * @param tie     how far behind the pins the tie rod's balls are
 * @param tieIn   how far in from them
 * @param tieDown how far under the wheels' middles
 * @param round   how far round its rods are
 * @param ball    how far round its balls are
 * @param ahead   how far the gear's arm swings ahead, which turns the wheels to the left, in degrees
 * @param back    how far back
 */
record SteerRods(double pitman, double hang, double arm, double armUp, double tie, double tieIn, double tieDown,
                 double round, double ball, double ahead, double back) {
}
