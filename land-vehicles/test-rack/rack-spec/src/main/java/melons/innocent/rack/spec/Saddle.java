package melons.innocent.rack.spec;

/**
 * The plate between the bed and what stands on it, in centimetres.
 *
 * @param wide   how wide it is, across the bed
 * @param length how long, along it
 * @param thick  how thick
 */
public record Saddle(double wide, double length, double thick) {

    public Saddle {
        if (!(wide > 0 && length > 0 && thick > 0)) {
            throw new IllegalArgumentException("a saddle is some size: " + wide + ", " + length + ", " + thick);
        }
    }
}
