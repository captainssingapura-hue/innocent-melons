package melons.innocent.core.gauges;

import java.util.Locale;

/**
 * What a gauge had between two readings: how many times it was fed, the sum of what it was fed, and the largest.
 *
 * @param count how many times it was fed
 * @param total the sum of what it was fed
 * @param most  the largest it was fed; nothing, where it was fed nothing
 */
public record Reading(long count, double total, double most) {

    /** The mean of what it was fed; nothing, where it was fed nothing. */
    public double mean() {
        return count == 0 ? 0 : total / count;
    }

    /** It said by {@code words} (see {@link Gauge}), over {@code seconds} gone since the reading before. */
    public String said(final String words, final double seconds) {
        final double over = seconds > 0 ? seconds : 1;
        return String.format(Locale.ROOT, words, figure(mean()), figure(most), figure(total), figure(count / over),
                figure(total / over));
    }

    /** {@code value} written as finely as is worth reading: two places under ten, one under a hundred, else none. */
    private String figure(final double value) {
        final double size = Math.abs(value);
        return String.format(Locale.ROOT, size < 10 ? "%.2f" : size < 100 ? "%.1f" : "%.0f", value);
    }
}
