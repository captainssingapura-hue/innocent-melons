package melons.innocent.core.vehicles;

import java.util.List;

/**
 * One axle of a vehicle and the wheels on it, however many: one, as a motorcycle has; one out to one side, as a sidecar
 * has; a pair; or two pairs, as under a load. In metres and radians.
 *
 * @param behind  how far behind the vehicle's own nought it is
 * @param across  where the middle of each of its wheels is, to the right as it is more
 * @param tyre    the tyre on each
 * @param driven  whether what drives the vehicle turns them
 * @param locks   whether they can be made to turn as one, if they are driven
 * @param lock    how far they are steered at most; nought where they are not
 * @param springs how they are held
 */
public record Axle(double behind, List<Double> across, Tyre tyre, boolean driven, boolean locks, double lock,
                   Springs springs) {

    public Axle {
        across = List.copyOf(across);
        if (across.isEmpty() || !(lock >= 0 && lock < Math.PI / 2)) {
            throw new IllegalArgumentException("an axle has wheels, and steers less than square across: " + across
                    + ", " + lock);
        }
    }

    /** A pair of wheels {@code track} apart, or two pairs that far apart from the middle of each, not driven. */
    public Axle(final double behind, final double track, final Tyre tyre, final Springs springs) {
        this(behind, List.of(-track / 2, track / 2), tyre, false, false, 0, springs);
    }

    /** The same, driven. */
    public Axle driven(final boolean locking) {
        return new Axle(behind, across, tyre, true, locking, lock, springs);
    }

    /** The same, driven or not. */
    Axle turned(final boolean by) {
        return new Axle(behind, across, tyre, by, locks && by, lock, springs);
    }

    /** The same, steered as far as {@code most}. */
    public Axle steered(final double most) {
        return new Axle(behind, across, tyre, driven, locks, most, springs);
    }

    /** The same on tyres of another size. */
    public Axle on(final Tyre other) {
        return new Axle(behind, across, other, driven, locks, lock, springs);
    }

    /** The same, each wheel two side by side, {@code apart} from the middle of the one to that of the other. */
    public Axle twinned(final double apart) {
        return new Axle(behind, across.stream().flatMap(at -> List.of(at - apart / 2, at + apart / 2).stream())
                .toList(), tyre, driven, locks, lock, springs);
    }

    /** The same, so far {@code behind}, its wheels {@code track} apart, held by {@code other}. */
    Axle placed(final double back, final double track, final Springs other) {
        final double half = track() / 2;
        return new Axle(back, half == 0 ? across : across.stream().map(at -> Math.signum(at) * (track / 2
                + (Math.abs(at) - half))).toList(), tyre, driven, locks, lock, other);
    }

    /** How far apart its wheels are, middle to middle; of two pairs, the middles of those. Nought, of one wheel. */
    public double track() {
        final double right = across.stream().filter(at -> at > 0).mapToDouble(at -> at).average().orElse(0);
        return across.stream().anyMatch(at -> at < 0) ? 2 * right : 0;
    }
}
