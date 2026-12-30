package melons.innocent.demos.roads.ride;

import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Figures;
import melons.innocent.core.onboard.Held;
import melons.innocent.core.onboard.Phase;
import melons.innocent.core.onboard.Readings;

/**
 * An aeroplane's flight display, as whoever flies it has it before them: how it lies in the air, in the middle; how
 * fast it goes on its left, how high it is on its right and how fast it climbs beside that; which way it points, under
 * it; what flies it and what that is about, over it; and on the way in to a strip, how far from that way it is. What
 * the system on board holds is violet; what is to be minded is amber, or red.
 *
 * @param left where its left edge is, across the picture
 * @param foot and its foot, up that
 */
record FlightDisplay(double left, double foot) {

    static final double WIDE = 1.06;
    static final double TALL = 0.68;
    private static final double KMH = 3.6;
    private static final double SIZE = 0.2;
    private static final double ASIDE = 0.27;
    /** How high over the ground that is said, and where it is minded, in metres. */
    private static final double LOW = 150;
    private static final double MINDED = 30;
    /** How near stalling it is said. */
    private static final double STALLS = 0.88;
    /** How far off the way in all its scale is, to the side and up, in radians. */
    private static final double SIDE = Math.toRadians(2.5);
    private static final double SLOPE = Math.toRadians(1);
    /** How fast it climbs at the end of that scale, in metres a second. */
    private static final double CLIMBS = 10;

    private double x() {
        return left + WIDE / 2 - 0.02;
    }

    private double y() {
        return foot + 0.36;
    }

    /** It with {@code pen}, of what is {@code seen}, flown by {@code pilot}. */
    void drawn(final Pen pen, final AtControls.Seen seen, final Pilot pilot) {
        final Readings reads = new Readings(seen.now());
        final Figures of = pilot.onboard().of();
        final Optional<Held> held = pilot.onboard().by().compareTo(By.EASED) < 0 || pilot.onboard().by() == By.WHOLE
                ? Optional.of(pilot.onboard().held()) : Optional.empty();
        new Attitude(x(), y(), SIZE).drawn(pen, reads);
        final double stalls = of.stalls(seen.now().controls().flaps());
        final boolean slow = !reads.rolling() && seen.now().nears() > STALLS;
        final boolean fast = reads.speed() > of.speeds().never();
        final double kmh = reads.speed() * KMH;
        final Tape speeds = new Tape(x() - ASIDE, y(), SIZE, 45, 10, 2, false);
        speeds.drawn(pen, kmh, slow || fast ? pen.red() : pen.light());
        speeds.barred(pen, 0, stalls * KMH, kmh, pen.red());
        speeds.barred(pen, of.speeds().never() * KMH, 10_000, kmh, pen.red());
        held.ifPresent(one -> speeds.marked(pen, one.speed() * KMH, kmh, pen.held()));
        final double high = reads.high() - pilot.ground();
        final Tape highs = new Tape(x() + ASIDE, y(), SIZE, 65, 10, 5, true);
        highs.drawn(pen, high, pen.light());
        highs.barred(pen, -10_000, high - seen.high(), high, pen.amber());
        held.ifPresent(one -> highs.marked(pen, one.high() - pilot.ground(), high, pen.held()));
        climbs(pen, reads.climbs());
        new Compass(x(), y() - 1.3 * SIZE, 1.35 * SIZE).drawn(pen, reads.heading(), reads.track(), held.map(one ->
                OptionalDouble.of(one.heading())).orElse(OptionalDouble.empty()));
        if (seen.high() < LOW && !reads.rolling()) {
            pen.middle(String.format(Locale.ROOT, "%.0f M", seen.high()), x(), y() - 0.88 * SIZE, seen.high() < MINDED
                    ? pen.amber() : pen.light());
        }
        if (slow) {
            pen.middle("STALL", x(), y() + 0.5 * SIZE, pen.red());
        }
        if (!reads.rolling()) {
            new WayIn.Found(pilot.strips()).by(reads).ifPresent(in -> comesIn(pen, in));
        }
        blows(pen, reads);
        flies(pen, pilot);
    }

    /** Which way the wind comes from and how fast it is, where there is any. */
    private void blows(final Pen pen, final Readings reads) {
        final double fast = Math.hypot(reads.wind().across(), reads.wind().along());
        if (fast > 0.5) {
            final double from = Math.toDegrees(Math.atan2(-reads.wind().across(), -reads.wind().along()));
            pen.text(String.format(Locale.ROOT, "WIND %03.0f/%.0f", (from + 360) % 360, fast * KMH), left, foot + TALL
                    - 0.075, pen.dim());
        }
    }

    /** What flies it, and what that is about. */
    private void flies(final Pen pen, final Pilot pilot) {
        final By by = pilot.onboard().by();
        final double top = foot + TALL - 0.03;
        final Vec3 colour = by == By.BARE ? pen.amber() : by == By.ITSELF || by == By.WHOLE ? pen.green() : pen.light();
        pen.text(switch (by) {
            case ITSELF -> "AUTOPILOT";
            case HELPED -> "BY HAND, MUCH HELPED";
            case EASED -> "BY HAND, HELPED";
            case BARE -> "BY HAND, NOT HELPED";
            case WHOLE -> pilot.onboard().journey().orElseThrow().phase().said().toUpperCase(Locale.ROOT);
        }, left, top, colour);
        if (by == By.WHOLE && pilot.onboard().journey().orElseThrow().phase() != Phase.STANDS) {
            pen.ends("TO " + pilot.onboard().journey().orElseThrow().route().to().called().toUpperCase(Locale.ROOT),
                    left + WIDE - 0.02, top, pen.held());
        }
    }

    private void climbs(final Pen pen, final double fast) {
        final double at = x() + ASIDE + 0.2;
        final double up = SIZE * Math.clamp(fast / CLIMBS, -1, 1);
        pen.line(at, y() - SIZE, at, y() + SIZE, Pen.THIN, pen.dim());
        pen.line(at - 0.012, y(), at + 0.012, y(), Pen.THIN, pen.light());
        if (Math.abs(up) > Pen.THIN) {
            pen.line(at, y(), at, y() + up, 1.5 * Pen.THICK, pen.light());
        }
        pen.middle(String.format(Locale.ROOT, "%+.1f", fast), at - 0.015, y() + SIZE + 0.03, pen.light());
    }

    /** Where the way in lies from the aeroplane: a mark on a scale under it, and one beside it. */
    private void comesIn(final Pen pen, final WayIn in) {
        final double low = y() - 1.12 * SIZE;
        final double beside = x() + 1.14 * SIZE;
        final double half = 0.7 * SIZE;
        for (int dot = -2; dot <= 2; dot++) {
            pen.line(x() + dot * half / 2, low - 0.006, x() + dot * half / 2, low + 0.006, Pen.THIN, pen.light());
            pen.line(beside - 0.006, y() + dot * half / 2, beside + 0.006, y() + dot * half / 2, Pen.THIN, pen.light());
        }
        pen.diamond(x() - half * Math.clamp(in.right() / SIDE, -1, 1), low, 0.014, pen.held());
        pen.diamond(beside, y() - half * Math.clamp(in.over() / SLOPE, -1, 1), 0.014, pen.held());
    }
}
