package melons.innocent.core.driving;

/**
 * A drivetrain that pulls with nothing until so long has gone, and then with a set pull: what the paper's trials ask,
 * speed held, or gathered evenly.
 *
 * @param after how long it waits, in seconds
 * @param pull  how hard it pulls after that
 * @param gone  how long has gone
 */
public record Pushed(double after, double pull, double gone) implements Drive {

    /** Pulling with nothing, ever. */
    public Pushed() {
        this(Double.POSITIVE_INFINITY, 0, 0);
    }

    @Override
    public Pulled pulled(final double speed, final Told told, final double seconds) {
        return new Pulled(new Pushed(after, pull, gone + seconds), gone >= after ? pull : 0);
    }

    @Override
    public double rpm() {
        return 0;
    }

    @Override
    public String gear() {
        return "-";
    }
}
