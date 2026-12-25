package melons.innocent.extended.travel;

/** How far up from where they stand an axle's two wheels are, against the vehicle, in centimetres. */
public record Lifted(double left, double right) {

    /** How far up its middle is. */
    public double middle() {
        return (left + right) / 2;
    }
}
