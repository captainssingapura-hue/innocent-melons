package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.List;
import java.util.stream.IntStream;

/**
 * How far off a film's camera can stand all through it with nothing between it and what it looks at: found by going
 * through the run before the film is made. Where it must stand nearer, it does by a lens as much shorter, so that what
 * it looks at is as large. It goes in well before it must and out well after, slowly.
 *
 * @param shares the share of its way off that is clear, at moments of the run; none, and all of it always is
 * @param apart  how far apart the moments are, in seconds
 */
public record Sight(List<Double> shares, double apart) {

    /** For how long before a moment and after it what must be then is held to, and for how long it goes there. */
    private static final double AROUND = 2;

    public Sight {
        shares = List.copyOf(shares);
    }

    /** All clear. */
    public Sight() {
        this(List.of(), 1);
    }

    /** The same, never further off than it is clear, and going in and out slowly. */
    public Sight slowly() {
        final int around = (int) Math.round(AROUND / apart);
        final List<Double> held = shares.isEmpty() ? shares : IntStream.range(0, shares.size()).mapToObj(at -> near(
                shares, at, around).stream().mapToDouble(Double::doubleValue).min().orElse(1)).toList();
        return new Sight(IntStream.range(0, held.size()).mapToObj(at -> near(held, at, around).stream().mapToDouble(
                Double::doubleValue).average().orElse(1)).toList(), apart);
    }

    /** {@code camera}, {@code at} seconds on, as near {@code head} as it must be. */
    public Camera nearer(final Camera camera, final Vec3 head, final double at) {
        final double share = share(at);
        if (share >= 1) {
            return camera;
        }
        final double field = 2 * Math.toDegrees(Math.atan(Math.tan(Math.toRadians(camera.fieldOfView()) / 2) / share));
        return new Camera(head.plus(camera.eye().minus(head).times(share)), camera.right(), camera.up(), camera
                .ahead(), field, camera.near());
    }

    private double share(final double at) {
        if (shares.isEmpty()) {
            return 1;
        }
        final double on = Math.clamp(at / apart, 0, shares.size() - 1.0);
        final int from = Math.min((int) on, Math.max(0, shares.size() - 2));
        final double was = shares.get(from);
        return was + (shares.get(Math.min(from + 1, shares.size() - 1)) - was) * (on - from);
    }

    private List<Double> near(final List<Double> of, final int at, final int around) {
        return of.subList(Math.max(0, at - around), Math.min(of.size(), at + around + 1));
    }
}
