package melons.innocent.maps.aotai.road;

/**
 * A ramp winding round and round above itself, to go up or down where the road has no room to do so along the ridge.
 *
 * @param radius how far its middle line is from what it winds round, in metres
 * @param rise   how much higher each turn ends than it began
 */
public record Spiral(double radius, double rise) {

    /** The road's: 200 m across, for 50 km/h, and 30 m a turn, so both carriageways can wind up one tower by halves. */
    public Spiral() {
        this(100, 30);
    }

    /** How long a turn is, driven. */
    public double turn() {
        return Math.hypot(2 * Math.PI * radius, rise);
    }

    /** How steep it is along its middle line. */
    public double slope() {
        return rise / (2 * Math.PI * radius);
    }
}
