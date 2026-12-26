package melons.innocent.extended.seats;

/**
 * What a car's rear bench is in: a pan stepped up from the floor, a tunnel along the middle of that up to it, and a
 * wall behind that the bench's back leans over, in centimetres in the car's own frame.
 *
 * @param pan  how high the pan is
 * @param heel where along its front edge is, the floor going on ahead of it lower down
 * @param wall where along the wall is
 * @param top  how high that goes
 * @param half how far off the middle the tunnel's sides are
 * @param over how high its top is
 */
public record BenchRoom(double pan, double heel, double wall, double top, double half, double over) {
}
