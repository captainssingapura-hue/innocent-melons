package melons.innocent.frame.spec;

/**
 * Where something the frame carries, or is held together by, meets a rail's side, halfway up it.
 *
 * @param name  what meets it there
 * @param along where, ahead of the front axle in centimetres; behind it less than nought
 * @param outer whether on the rail's outer side; else on its inner
 */
public record Mount(String name, double along, boolean outer) {
}
