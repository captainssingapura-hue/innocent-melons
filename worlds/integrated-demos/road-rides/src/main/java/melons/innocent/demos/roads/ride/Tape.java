package melons.innocent.demos.roads.ride;

import java.util.Locale;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A scale that slides up and down past what it reads just now, as an instrument shows a speed or a height.
 *
 * @param x     where its edge toward the middle of the instrument is, across the picture
 * @param y     where it is read, up that
 * @param tall  how far it goes up and down from there
 * @param reads how much is seen of it either way
 * @param apart how far apart its lines are, and
 * @param named every how many of them say what they are
 * @param right whether its figures are to the right of that edge
 */
record Tape(double x, double y, double tall, double reads, int apart, int named, boolean right) {

    private static final double LINE = 0.02;
    private static final double WIDE = 0.15;

    /** It as it reads {@code now}. */
    void drawn(final Pen pen, final double now, final Vec3 colour) {
        pen.line(x, y - tall, x, y + tall, Pen.THIN, pen.dim());
        for (long mark = (long) Math.ceil((now - reads) / apart); mark * apart <= now + reads; mark++) {
            final double at = at(mark * apart, now);
            pen.line(x, at, x + (right ? LINE : -LINE), at, Pen.THIN, pen.light());
            if (mark % named == 0 && Math.abs(at - y) > 1.1 * Pen.LETTER) {
                said(pen, mark * apart, at, pen.dim());
            }
        }
        said(pen, Math.round(now), y, colour);
        final double far = x + (right ? WIDE : -WIDE);
        pen.over().box(pen.pass(), Math.min(x, far), y - 0.72 * Pen.LETTER, Math.max(x, far), y + 0.72 * Pen.LETTER,
                Pen.THIN, colour);
    }

    /** A mark at {@code what}, or at the end of what is seen that that is beyond. */
    void marked(final Pen pen, final double what, final double now, final Vec3 colour) {
        final double at = at(Math.clamp(what, now - reads, now + reads), now);
        pen.line(x, at - LINE / 2, x, at + LINE / 2, 2.2 * Pen.THICK, colour);
    }

    /** Along its edge, from one reading to another, as much of that as is seen. */
    void barred(final Pen pen, final double from, final double to, final double now, final Vec3 colour) {
        final double low = Math.max(from, now - reads);
        final double high = Math.min(to, now + reads);
        if (low < high) {
            pen.line(x, at(low, now), x, at(high, now), Pen.THICK, colour);
        }
    }

    private double at(final double what, final double now) {
        return y + tall * (what - now) / reads;
    }

    private void said(final Pen pen, final long what, final double at, final Vec3 colour) {
        final String text = String.format(Locale.ROOT, "%d", what);
        if (right) {
            pen.text(text, x + 1.5 * LINE, at, colour);
        } else {
            pen.ends(text, x - 1.5 * LINE, at, colour);
        }
    }
}
