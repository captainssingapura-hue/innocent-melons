package melons.innocent.frame.pickup.axles;

/**
 * What steers a live front axle, ahead of it: a tie rod from one wheel's carrier to the other's; a drag link that
 * pushes it, near its right end; and the arm on the steering gear's shaft, inside the left rail, which swings that. In
 * centimetres.
 *
 * @param tieIn    how far inboard of the wheel's middle the tie rod's ends are
 * @param tieUnder how far under the axle's middle
 * @param tieAhead how far ahead of it
 * @param dragIn   how far inboard of the wheel's middle the drag link meets it
 * @param dragOver how far over the tie rod's middle that is
 * @param pitman   how far out to the left the arm's end is
 * @param pitmanUp how high over the bottom of the rails' middle
 * @param ahead    how far ahead of the axle that is, straight ahead
 * @param arm      how long the arm is
 * @param round    how far round the rods are
 * @param ball     how far round the balls at their ends are
 */
record Linkage(double tieIn, double tieUnder, double tieAhead, double dragIn, double dragOver, double pitman,
               double pitmanUp, double ahead, double arm, double round, double ball) {
}
