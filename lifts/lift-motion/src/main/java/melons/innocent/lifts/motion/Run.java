package melons.innocent.lifts.motion;

/**
 * A car's way from standing to standing: it gathers speed and loses it no more quickly than it may, and that itself
 * changes no more quickly than it may, so nobody in it is jolted. Where it is at any moment is worked out exactly, so
 * it comes to just where it is to.
 *
 * @param from    where it begins, in centimetres
 * @param to      where it ends
 * @param speed   the fastest it goes, in centimetres a second
 * @param gathers how quickly it gathers speed at most, in centimetres a second each second
 * @param eases   how quickly that changes, in the same each second
 */
public record Run(double from, double to, double speed, double gathers, double eases) {

    private static final int HALVES = 80;

    public Run {
        if (!(speed > 0) || !(gathers > 0) || !(eases > 0)) {
            throw new IllegalArgumentException("a run that goes: " + speed + ", " + gathers + ", " + eases);
        }
    }

    private double far() {
        return Math.abs(to - from);
    }

    /** How long it takes to come to {@code peak} from standing. */
    private double gathering(final double peak) {
        final double most = Math.min(gathers, Math.sqrt(peak * eases));
        return most == 0 ? 0 : peak / most + most / eases;
    }

    /** The fastest it comes to go: its speed, or on a short way as fast as lets it stop in time. */
    private double peak() {
        // gathering speed evenly both ends, it goes half its fastest on the whole
        if (speed * gathering(speed) <= far()) {
            return speed;
        }
        double low = 0;
        double high = speed;
        for (int halved = 0; halved < HALVES; halved++) {
            final double middle = (low + high) / 2;
            if (middle * gathering(middle) > far()) {
                high = middle;
            } else {
                low = middle;
            }
        }
        return low;
    }

    /** How long it takes in all, in seconds. */
    public double seconds() {
        final double peak = peak();
        return peak == 0 ? 0 : 2 * gathering(peak) + (far() - peak * gathering(peak)) / peak;
    }

    /** Where it is so many {@code seconds} after it began. */
    public double at(final double seconds) {
        final double all = seconds();
        if (seconds >= all) {
            return to;
        }
        final double peak = peak();
        final double first = gathering(peak);
        final double gone = seconds <= first ? gathered(peak, seconds)
                : seconds <= all - first ? peak * first / 2 + peak * (seconds - first)
                : far() - gathered(peak, all - seconds);
        return from + Math.signum(to - from) * gone;
    }

    /** How far it has gone, gathering speed to {@code peak} for so many {@code seconds}. */
    private double gathered(final double peak, final double seconds) {
        final double most = Math.min(gathers, Math.sqrt(peak * eases));
        final double easing = most / eases;
        final double whole = gathering(peak);
        if (seconds <= easing) {
            return eases * seconds * seconds * seconds / 6;
        }
        final double eased = eases * easing * easing * easing / 6;
        final double going = most * easing / 2;
        if (seconds <= whole - easing) {
            final double steady = seconds - easing;
            return eased + going * steady + most * steady * steady / 2;
        }
        // the last of it is the first of it the other way about
        final double left = whole - seconds;
        return peak * whole / 2 - (peak * left - eases * left * left * left / 6);
    }
}
