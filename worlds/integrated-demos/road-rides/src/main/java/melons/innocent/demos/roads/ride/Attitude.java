package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.onboard.Readings;

/**
 * How an aircraft lies in the air, as an instrument shows it: the horizon as it would be seen through a round window,
 * with lines so many degrees over and under it; how far it leans, on a scale round the top; and a small mark where it
 * is going to, which on the way in to land is where it would come down.
 *
 * @param x    the window's middle, across the picture
 * @param y    and up it
 * @param size how far that is from its edge
 */
record Attitude(double x, double y, double size) {

    /** How many degrees up or down are seen of the horizon's either side, and how far apart its lines are. */
    private static final int SEEN = 16;
    private static final int APART = 5;
    private static final int STEEPEST = 85;

    void drawn(final Pen pen, final Readings reads) {
        final double per = size / Math.toRadians(SEEN);
        for (int mark = -STEEPEST; mark <= STEEPEST; mark += APART) {
            final double off = (Math.toRadians(mark) - reads.pitch()) * per;
            if (Math.abs(off) < 0.97 * size) {
                marked(pen, reads.bank(), mark, off);
            }
        }
        leans(pen, reads.bank());
        final Vec3 amber = pen.amber();
        pen.line(x - 0.5 * size, y, x - 0.2 * size, y, Pen.THICK, amber);
        pen.line(x + 0.2 * size, y, x + 0.5 * size, y, Pen.THICK, amber);
        pen.line(x - 0.01 * size, y, x + 0.01 * size, y, Pen.THICK, amber);
        goesTo(pen, reads, per);
    }

    /** A line so many degrees up, so far from the middle, across the window as it leans. */
    private void marked(final Pen pen, final double bank, final int mark, final double off) {
        final double room = Math.sqrt(size * size - off * off);
        final double half = mark == 0 ? room : Math.min(room, size * (mark % 10 == 0 ? 0.28 : 0.13));
        final double c = Math.cos(bank);
        final double s = Math.sin(bank);
        final double mx = x - off * s;
        final double my = y + off * c;
        final Vec3 colour = mark < 0 ? pen.amber().times(0.75) : pen.light();
        pen.line(mx - half * c, my - half * s, mx + half * c, my + half * s, mark == 0 ? Pen.THICK : Pen.THIN, colour);
        if (mark != 0 && mark % 10 == 0 && room > 0.55 * size) {
            pen.middle(String.valueOf(Math.abs(mark)), mx + (half + 0.03) * c, my + (half + 0.03) * s, colour);
        }
    }

    private void leans(final Pen pen, final double bank) {
        for (int tens = -6; tens <= 6; tens++) {
            final double at = Math.toRadians(10 * tens);
            final double out = size * (tens % 3 == 0 ? 1.12 : 1.06);
            if (Math.abs(tens) < 4 || Math.abs(tens) == 6) {
                pen.line(x + size * Math.sin(at), y + size * Math.cos(at), x + out * Math.sin(at), y + out * Math.cos(
                        at), Pen.THIN, pen.light());
            }
        }
        final double inner = 0.86 * size;
        pen.line(x - inner * Math.sin(bank), y + inner * Math.cos(bank), x - size * Math.sin(bank), y + size * Math.cos(
                bank), Pen.THICK, Math.abs(bank) > Math.toRadians(45) ? pen.red() : pen.amber());
    }

    private void goesTo(final Pen pen, final Readings reads, final double per) {
        final double up = (reads.path() - reads.pitch()) * per;
        final double aside = reads.slips() * per;
        final double at = Math.hypot(up, aside);
        if (reads.speed() > 10 && at < 0.9 * size) {
            final double c = Math.cos(reads.bank());
            final double s = Math.sin(reads.bank());
            final double px = x + aside * c - up * s;
            final double py = y + aside * s + up * c;
            pen.diamond(px, py, 0.055 * size, pen.green());
            pen.line(px - 0.15 * size, py, px - 0.055 * size, py, Pen.THIN, pen.green());
            pen.line(px + 0.055 * size, py, px + 0.15 * size, py, Pen.THIN, pen.green());
        }
    }
}
