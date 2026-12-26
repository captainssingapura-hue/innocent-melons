package melons.innocent.extended.seats;

/**
 * What a truck's seat stands in, of the cab it is in, in centimetres in the cab's own frame.
 *
 * @param floor how high the floor's top is
 * @param heel  how high the driver's heel is on it
 * @param cross how high the middles are of the crossmembers under the floor
 * @param deep  how deep those are
 * @param from  where between two of them the boxes begin that bear the seat
 * @param to    and where they end
 */
public record TruckSeatRoom(double floor, double heel, double cross, double deep, double from, double to) {
}
