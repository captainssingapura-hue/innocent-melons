package melons.innocent.sound.voices;

/**
 * A turbocharger's turbine where an engine's pipes meet, as its exhaust is heard through it: the wheel stands in the
 * gas's way and is spun by it, so it takes a share of each pulse's strength and smooths what is left of it, the sharp
 * front of each gush blunted over what is quicker than its corner. Where none is fitted it takes nothing, and the
 * pipes meet in the silencer as they always did.
 *
 * <p>Its corner, 1,000 Hz unless said, is Claude's estimate, set by the spectrum: a turbocharged engine's exhaust keeps
 * its firing's low lines and loses its rasp.
 *
 * @param takes  how much of each pulse's strength it takes, from nought, none fitted, to under one
 * @param corner over how many hertz what passes it is smoothed away
 */
public record Turbine(double takes, double corner) {

    /** Its corner, unless said. */
    private static final double CORNER = 1_000;

    public Turbine {
        if (!(takes >= 0 && takes < 1 && corner > 0)) {
            throw new IllegalArgumentException("a turbine taking less than all of a pulse, smoothing over some note: "
                    + takes + ", " + corner + " Hz");
        }
    }

    /** One taking {@code takes} of each pulse, smoothing over 1,000 Hz. */
    public Turbine(final double takes) {
        this(takes, CORNER);
    }

    /** None fitted: the pipes meet in the silencer as they are. */
    public Turbine() {
        this(0);
    }

    /** Whether one is fitted at all. */
    public boolean fitted() {
        return takes > 0;
    }
}
