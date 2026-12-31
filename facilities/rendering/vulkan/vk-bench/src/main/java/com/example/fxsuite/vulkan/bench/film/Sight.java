package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * How far off a film's camera can stand all through it with nothing between it and what it looks at: found by going
 * through the run before the film is made. Where it must stand nearer, it does by a lens as much shorter, so that what
 * it looks at is as large. It goes in well before it must and out well after, slowly.
 *
 * @param shares the share of its way off that is clear, at moments of the run; none, and all of it always is
 * @param pieces which of the film's pieces each moment is in: what one must do is nothing to the next
 * @param begins when the first of them is, in seconds
 * @param apart  how far apart the moments are, in seconds
 * @param flown  where the camera of each piece that is flown goes, by which piece it is
 */
public record Sight(List<Double> shares, List<Integer> pieces, double begins, double apart,
                    Map<Integer, Flight> flown) {

    /** For how long before a moment and after it what must be then is held to, and for how long it goes there. */
    static final double AROUND = 2;

    public Sight {
        shares = List.copyOf(shares);
        pieces = List.copyOf(pieces);
        flown = Map.copyOf(flown);
    }

    /** With none flown. */
    public Sight(final List<Double> shares, final List<Integer> pieces, final double begins, final double apart) {
        this(shares, pieces, begins, apart, Map.of());
    }

    /** All clear. */
    public Sight() {
        this(List.of(), List.of(), 0, 1);
    }

    /** The same, never further off than it is clear, and going in and out slowly. */
    public Sight slowly() {
        final int around = (int) Math.round(AROUND / apart);
        final List<Double> held = shares.isEmpty() ? shares : IntStream.range(0, shares.size()).mapToObj(at -> near(
                shares, at, around).stream().mapToDouble(Double::doubleValue).min().orElse(1)).toList();
        return new Sight(IntStream.range(0, held.size()).mapToObj(at -> near(held, at, around).stream().mapToDouble(
                Double::doubleValue).average().orElse(1)).toList(), pieces, begins, apart, flown);
    }

    /** How the {@code piece}th piece is flown, where it is. */
    Optional<Flight> flown(final int piece) {
        return Optional.ofNullable(flown.get(piece));
    }

    /** {@code camera}, {@code at} seconds on and in the {@code piece}th piece, as near {@code head} as it must be. */
    public Camera nearer(final Camera camera, final Vec3 head, final double at, final int piece) {
        final double share = share(at, piece);
        if (share >= 1) {
            return camera;
        }
        final double field = 2 * Math.toDegrees(Math.atan(Math.tan(Math.toRadians(camera.fieldOfView()) / 2) / share));
        return new Camera(head.plus(camera.eye().minus(head).times(share)), camera.right(), camera.up(), camera
                .ahead(), field, camera.near());
    }

    private double share(final double at, final int piece) {
        if (shares.isEmpty()) {
            return 1;
        }
        final double on = Math.clamp((at - begins) / apart, 0, shares.size() - 1.0);
        final int from = Math.min((int) on, Math.max(0, shares.size() - 2));
        final int to = Math.min(from + 1, shares.size() - 1);
        if (!pieces.get(from).equals(pieces.get(to))) {
            // cut from one to the other between them
            return shares.get(pieces.get(from) == piece ? from : to);
        }
        return shares.get(from) + (shares.get(to) - shares.get(from)) * (on - from);
    }

    private List<Double> near(final List<Double> of, final int at, final int around) {
        int first = at;
        while (first > Math.max(0, at - around) && pieces.get(first - 1).equals(pieces.get(at))) {
            first--;
        }
        int last = at;
        while (last < Math.min(of.size() - 1, at + around) && pieces.get(last + 1).equals(pieces.get(at))) {
            last++;
        }
        return of.subList(first, last + 1);
    }
}
