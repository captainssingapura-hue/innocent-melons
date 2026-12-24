package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;

/**
 * What a frame is told, for every look drawn in it: how the camera sees, and the light. Filled for a picture of a
 * given shape, since the camera's flattening depends on how wide the picture is for its height; with shadows, or
 * with none; or filled for the sun's own picture of the frame, which is drawn first where there are shadows.
 */
public record Framed(Laid laid, Camera camera, Light light, boolean mirrors, boolean bright, Lamped lamped,
                     double easing) {

    /** How many of the sun's picture's pixels a point is eased the way its surface faces, before it is looked up. */
    private static final double EASED = 2;
    /** How many of them nearer the sun it is then counted, so that what is exactly as near is in the sun. */
    private static final double NEARER = 0.5;
    /** How far a point is eased the way its surface faces before a ray is sent from it, in centimetres. */
    private static final double RAY_EASED = 0.5;
    /** How far a ray toward the sun reaches, in centimetres: ten kilometres. */
    private static final double RAY_REACHES = 1_000_000;

    /** A frame in which what mirrors shows what stands across from it, wherever rays are asked. */
    public Framed(final Laid laid, final Camera camera, final Light light) {
        this(laid, camera, light, true);
    }

    /** A frame of brightness as it always was, in which what mirrors shows what stands as {@code mirrors} says. */
    public Framed(final Laid laid, final Camera camera, final Light light, final boolean mirrors) {
        this(laid, camera, light, mirrors, false, new Lamped(Lighting.GLOW, 0, 1, 0), RAY_EASED);
    }

    /**
     * The same frame, its brightness true where {@code truly}: its light said in candelas a square metre, what a
     * thing gives of its own as bright as the thing says, and nothing held to what a screen shows; for a frame drawn
     * on a wide picture. Otherwise as it always was.
     */
    public Framed brightened(final boolean truly) {
        return new Framed(laid, camera, light, mirrors, truly, lamped, easing);
    }

    /**
     * The same frame, a point eased so many centimetres the way its surface faces before a ray is sent from it: more
     * than the half that is usual, for what is drawn a little off where rays meet it.
     */
    public Framed eased(final double centimetres) {
        return new Framed(laid, camera, light, mirrors, bright, lamped, centimetres);
    }

    /**
     * How lights light a frame: the way ({@link Lighting}); which time of how many its one picture is being made, from
     * nothing; and the picture's own number, which with the time and the pixel is all a chance is worked out from.
     */
    public record Lamped(Lighting way, int time, int times, long picture) {
    }

    /**
     * The same frame, lit by lights as {@code with} says: what only a look built to be lit by lights heeds, where
     * brightness is true and the looks are handed lights ({@link com.example.fxsuite.vulkan.device.Target#lit}).
     */
    public Framed lamped(final Lamped with) {
        return new Framed(laid, camera, light, mirrors, bright, with, easing);
    }

    /**
     * The same frame, in which what mirrors shows what stands across from it or, {@code shown} being false, only
     * the sky and the ground as it did before rays were asked of mirrors. It tells only a frame drawn by rays.
     */
    public Framed mirroring(final boolean shown) {
        return new Framed(laid, camera, light, shown, bright, lamped, easing);
    }

    /** The frame's block, filled, for a picture {@code aspect} times as wide as it is tall, with no shadows. */
    public Filling filling(final double aspect) {
        return lit(camera.seen(aspect)).with("beam", new double[16]).with("eased", 0, 0);
    }

    /**
     * The same, with shadows: each look looks up, in the sun's own picture drawn through {@code beam} and
     * {@code pixels} wide, how much of the sun reaches each point it draws.
     */
    public Filling filling(final double aspect, final Beam beam, final int pixels) {
        final double pixel = beam.pixel(pixels);
        return lit(camera.seen(aspect)).with("beam", fromTheEye(beam).columns())
                .with("eased", EASED * pixel, NEARER * pixel / (2 * beam.deep()));
    }

    /**
     * The frame's block for the sun's own picture, drawn through {@code beam}: things stand where they do for the
     * camera, the eye at the middle, and are seen from the sun.
     */
    public Filling beamed(final Beam beam) {
        return lit(fromTheEye(beam)).with("beam", new double[16]).with("eased", 0, 0);
    }

    /** Where the sun's picture has a point that is said as the camera sees it, the eye at the middle. */
    private Mat4 fromTheEye(final Beam beam) {
        return beam.seen().times(new Mat4(camera.eye()));
    }

    /**
     * The same, with shadows found by rays: each look sends a ray from each point it draws toward the sun, and
     * the point is in shadow where anything stands along it. Only for looks laid out to ask rays.
     */
    public Filling rayed(final double aspect) {
        if (!laid.rays()) {
            throw new IllegalStateException("these looks are laid out to ask no rays");
        }
        return lit(camera.seen(aspect)).with("beam", new double[16]).with("eased", 0, 0)
                .with("rays", easing, RAY_REACHES).with("mirrors", mirrors ? 1 : 0);
    }

    private Filling lit(final Mat4 seen) {
        return new Filling(laid.frame())
                .with("rays", 0, 0)
                .with("mirrors", 0)
                .with("bright", bright ? 1 : 0)
                .with("eye", three(camera.eye()))
                .with("lamps", lamped.way().ordinal(), lamped.time(), lamped.picture(), lamped.times())
                .with("seen", seen.columns())
                .with("sunTowards", three(light.sunTowards()))
                .with("sun", three(light.sun()))
                .with("ambient", three(light.ambient()))
                .with("sky", three(light.sky()))
                .with("ground", three(light.ground()));
    }

    private double[] three(final Vec3 of) {
        return new double[] {of.x(), of.y(), of.z()};
    }
}
