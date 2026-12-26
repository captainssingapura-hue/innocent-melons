package melons.innocent.testkit.playground;

import com.example.fxsuite.vulkan.space.Vec3;

/** How a lane comes out for a figure that keeps going along it, with the colour its start is marked in. */
public enum Outcome {
    /** It gets to the end on its feet all the way. */
    WALKED("walked over", new Vec3(0.15, 0.65, 0.2)),
    /** It gets to the end, having climbed something on the way. */
    CLIMBED("climbed over", new Vec3(0.95, 0.65, 0.1)),
    /** It is stopped on the way, and stays on its feet. */
    STOPPED("stopped at", new Vec3(0.75, 0.1, 0.1)),
    /** It leaves the surface on the way, and falls. */
    FELL("fallen from", new Vec3(0.15, 0.3, 0.8)),
    /** It leaves the surface on the way and never comes down: held up by what is no surface. */
    HUNG("left hanging", new Vec3(0.6, 0.1, 0.6)),
    /** Not yet settled: to be judged by eye. */
    OPEN("not yet settled", new Vec3(0.85, 0.85, 0.85));

    private final String words;
    private final Vec3 tint;

    Outcome(final String words, final Vec3 tint) {
        this.words = words;
        this.tint = tint;
    }

    /** It said in words. */
    public String words() {
        return words;
    }

    /** The colour it is marked in. */
    public Vec3 tint() {
        return tint;
    }
}
