package melons.innocent.sound.voices;

import java.util.List;

/**
 * What a diesel's voice has that is not a petrol engine's. Its air is never throttled, only its fuel, so it breathes as
 * loudly pulling or not; its fuel knocks as it lights ({@link Knock}); off its fuel it turns over quietly and evenly,
 * with no bangs in its pipe; and its brake, where that is on, lets the air each cylinder has squeezed out into its pipe
 * just before it would push the piston down again, and what was let out leaves the cylinder so empty that gas gulps
 * back in when its valves next open. At its limit it is only given less fuel, so nothing is cut.
 *
 * @param fired  the gas a cylinder lets out when it has burnt all it can
 * @param idling how strong that is with hardly any fuel, a share of one
 * @param braked what goes through a braked cylinder's valves instead
 * @param knock  how it knocks
 */
public record Diesel(Gust fired, double idling, List<Gust> braked, Knock knock) {

    /** How much of what it lets out follows how hard it works, the rest how far its pedal is down. */
    private static final double WORKED = 0.8;
    /** How much of the idle's gust a cylinder with no fuel lets out: the air it drew in. */
    private static final double MOTORED = 0.5;

    public Diesel {
        braked = List.copyOf(braked);
        if (!(idling >= 0 && idling <= 1)) {
            throw new IllegalArgumentException("it idles on less than all its fuel: " + idling);
        }
    }

    /** How much of all the fuel it could burn it is given, its pedal {@code down} and working {@code load}. */
    double fuel(final double down, final double load) {
        return (1 - WORKED) * down + WORKED * load;
    }

    /** How strong a cylinder's gust is, given {@code fuel}, or none if not {@code burning}. */
    double lets(final boolean burning, final double fuel) {
        return burning ? idling + (1 - idling) * fuel : MOTORED * idling;
    }

    /**
     * Whether the cylinder that fires in place {@code c}, from nought, is braked, {@code share} of them being: taken as
     * evenly through the order as they can be, so of six fired from alternate halves of the engine, half are one
     * half's.
     */
    boolean brakes(final int c, final double share) {
        return c * share % 1 < share;
    }
}
