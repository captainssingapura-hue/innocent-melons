package melons.innocent.extended.running;

/**
 * An engine on a test stand at a moment.
 *
 * @param engine  how it is
 * @param braking how many of its cylinders its own brake is on in, a share of one
 * @param makes   how hard it turns its crank, in newton metres; less than nought where it has to be turned
 * @param taken   how hard the stand holds it back, which is what the stand reads; less than nought turning it
 * @param turned  how far its crank has turned since it was put there, in degrees
 */
public record Stood(Going.Engine engine, double braking, double makes, double taken, double turned) {

    /** Stopped. */
    public Stood() {
        this(new Going.Engine(), 0, 0, 0, 0);
    }

    /** What the stand takes from it, in kilowatts. */
    public double kilowatts() {
        return taken * engine.revs() * 2 * Math.PI / 60 / 1_000;
    }
}
