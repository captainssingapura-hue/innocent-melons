package melons.innocent.core.driving.balance;

import melons.innocent.core.step.Said;

/**
 * A motorcycle came to the edge it is kept within, a barrier or the pavement's edge where none is: on which side, how
 * squarely, and how fast it went before and after. In metres a second and radians.
 *
 * @param right  whether it was the right edge
 * @param square how squarely it came to it, nought along it to a right angle square on
 * @param before how fast it went before
 * @param after  how fast it goes along it after
 */
public record Met(boolean right, double square, double before, double after) implements Said {
}
