package melons.innocent.sound.voices;

/**
 * A pulse under way in an engine's voice: what it is, whose it is, how many samples old, how many it lasts, and how
 * strong. A firing is the gush of gas out of an opening exhaust valve into its pipe; an intake, the pull of a piston
 * going down with its intake open; a pop, gas lit late in the pipe off the throttle; a knock, a diesel's fuel lighting
 * and striking its block; and what its brake lets through, a gush that hisses, the way out so narrow.
 *
 * @param of       what it is
 * @param cylinder whose it is, by place in the spec
 * @param age      how many samples it has gone on
 * @param width    how many samples it lasts
 * @param strength how strong it is
 */
public record Pulse(Of of, int cylinder, int age, int width, double strength) {

    /** What a pulse is. */
    public enum Of {
        /** The exhaust's gush, as a cylinder's exhaust valve opens. */
        FIRING,
        /** The intake's pull. */
        INTAKE,
        /** A bang in the pipe. */
        POP,
        /** A diesel's fuel lighting. */
        KNOCK,
        /** What a diesel's brake lets through its exhaust valves. */
        BRAKED
    }
}
