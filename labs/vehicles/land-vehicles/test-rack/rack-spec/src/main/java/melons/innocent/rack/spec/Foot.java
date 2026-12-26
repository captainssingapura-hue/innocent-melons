package melons.innocent.rack.spec;

/**
 * Where a vehicle's wheel stands, said as the right one of a pair, in centimetres; and what it stands on. Two tyres
 * side by side, as a truck's are, are one foot.
 *
 * @param name   what the axle is called: "front"
 * @param out    how far the wheel's middle is from the vehicle's
 * @param along  how far ahead of the front axle it is; behind it, less than nought
 * @param radius how high its axle is over the ground
 * @param wide   how wide its tyre is, or its two and the gap between them
 */
public record Foot(String name, double out, double along, double radius, double wide) {

    public Foot {
        if (name == null || name.isBlank() || !(out > 0 && radius > 0 && wide > 0)) {
            throw new IllegalArgumentException("a wheel on the right, of some size: " + name);
        }
    }
}
