package melons.innocent.demos.roads.ride;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.signs.lettering.Fit;
import melons.innocent.signs.lettering.Flat;
import melons.innocent.signs.lettering.Glyphs;
import melons.innocent.signs.lettering.Letter;
import melons.innocent.signs.lettering.Triangle;
import melons.innocent.signs.lettering.Typeface;
import melons.innocent.signs.lettering.Writing;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * An emoji worn on the shelled robot's lower back, on the plate of its shell over its abdomen: the nearest to flat of
 * its back, and what a rider tucked over the tank shows to whoever follows. Its spine's frame stands a few millimetres
 * proud of the shell down the middle of that plate, so the emoji is worn to one side of it, on its right, where the
 * plate is flattest. One glyph of an emoji font installed on the machine, in one colour (Java reads no colour layers
 * of a font), as the sign lettering draws it: a flat sheet of its face, laid in the plane that lies nearest the back
 * over as much of it as the glyph covers, as far out as the furthest of the back under it (its shell, and its frame
 * where that shows) and a few millimetres more, so it cuts into nothing; it moves with the abdomen. Where the shell
 * under it is not there everywhere, or bends more than it may, it is not worn.
 *
 * @param glyph what is written: an emoji, or any character a font installed has; "none" for nothing
 * @param wide  how wide and high a box it is fitted to, cm, in the figure's own
 * @param clear how far out from the furthest of the back under it, cm
 * @param most  how far, at most, it may stand off the back anywhere, cm: past that, it would float
 */
record Emblem(String glyph, double wide, double clear, double most) {

    /** How finely the back is looked at, cm; and over what of it: across from its middle and up, cm. */
    private static final double FINE = 0.5;
    private static final double LEFT = -12;
    private static final double RIGHT = 16;
    private static final double LOW = 10;
    private static final double HIGH = 30;
    /** Where on the back its middle may be: on the spine, or so far to the figure's right; and up; cm in its own. */
    private static final double BESIDE = 6;
    private static final double FURTHEST = 10;
    private static final double LOWEST = 17;
    private static final double HIGHEST = 24;

    /** A watermelon unless {@code -Dride.emoji=} says, 7 cm square, 3 mm out from the back, at most 1.2 cm off it. */
    Emblem() {
        this(System.getProperty("ride.emoji", "\uD83C\uDF49"), 7, 0.3, 1.2);
    }

    /**
     * How it sits on the back of {@code avatar}: its sheet, in the body's frame as the figure is bound, and how far it
     * stands off the back, least and most; nothing where the figure has no shell there, the glyph has no ink, or no
     * place on the lower back is flat enough.
     */
    Optional<Sits> on(final Avatar avatar) {
        final List<Avatar.Piece> abdomen = avatar.pieces().stream().filter(p -> p.part() == Part.ABDOMEN).toList();
        if ("none".equalsIgnoreCase(glyph.strip()) || abdomen.stream().noneMatch(p -> p.paint() == Paint.SHELL)) {
            return Optional.empty();
        }
        final List<Letter> letters = new Writing(new Glyphs(new Typeface(List.of("Segoe UI Emoji",
                "Segoe UI Symbol")))).written(glyph, new Fit(wide, wide, true));
        final double[][] back = back(abdomen);
        Optional<Plate> best = Optional.empty();
        for (double across = 0; across <= FURTHEST; across = across < BESIDE ? BESIDE : across + 1) {
            for (double up = LOWEST; up <= HIGHEST; up += FINE) {
                final Optional<Plate> plate = plate(back, across, up);
                if (plate.isPresent() && (best.isEmpty() || plate.get().spread() < best.get().spread())) {
                    best = plate;
                }
            }
        }
        return letters.isEmpty() ? Optional.empty() : best.filter(p -> p.spread() + clear <= most).map(p -> new Sits(
                sheet(letters, p), clear, p.spread() + clear, p.across(), p.up()));
    }

    /**
     * The emblem as it sits: its sheet; how far it stands off the back, least and most, cm; where its middle is,
     * across to the figure's right and up, cm in the figure's own.
     *
     * @param sheet  its face
     * @param least  how near it comes to the back
     * @param most   how far it stands off it, at most
     * @param across how far across its middle is
     * @param up     how far up
     */
    record Sits(Mesh sheet, double least, double most, double across, double up) {
    }

    /**
     * The plane the back is nearest to under the glyph, its middle {@code across} and {@code up}: {@code z} as
     * {@code a + b x + c y}, moved out past the furthest of the back under it; how far the back lies from it at most.
     */
    private record Plate(double a, double b, double c, double spread, double across, double up) {

        double z(final double x, final double y) {
            return a + b * x + c * y;
        }
    }

    /** The plate under the glyph with its middle {@code across} and {@code up}; nothing where the back is missing. */
    private Optional<Plate> plate(final double[][] back, final double across, final double up) {
        final int spots = (int) Math.round(wide / FINE) + 1;
        final double[][] at = new double[spots * spots][];
        for (int i = 0; i < spots; i++) {
            for (int j = 0; j < spots; j++) {
                final double x = across - wide / 2 + i * FINE;
                final double y = up - wide / 2 + j * FINE;
                final double z = back[(int) Math.round((x - LEFT) / FINE)][(int) Math.round((y - LOW) / FINE)];
                if (Double.isNaN(z)) {
                    return Optional.empty();
                }
                at[i * spots + j] = new double[] {x, y, z};
            }
        }
        final double[] fit = new Planes().fitted(at);
        double out = Double.MAX_VALUE;
        double in = -Double.MAX_VALUE;
        for (final double[] p : at) {
            final double off = p[2] - (fit[0] + fit[1] * p[0] + fit[2] * p[1]);
            out = Math.min(out, off);
            in = Math.max(in, off);
        }
        return Optional.of(new Plate(fit[0] + out - clear, fit[1], fit[2], in - out, across, up));
    }

    /**
     * The furthest back of {@code pieces} behind each spot of a grid over the lower back, {@link #FINE} apart, as a
     * ray from behind would meet it first: each triangle laid over the spots it covers. Nothing where none covers.
     */
    private double[][] back(final List<Avatar.Piece> pieces) {
        final int wide = (int) Math.round((RIGHT - LEFT) / FINE) + 1;
        final int high = (int) Math.round((HIGH - LOW) / FINE) + 1;
        final double[][] z = new double[wide][high];
        for (final double[] column : z) {
            Arrays.fill(column, Double.NaN);
        }
        for (final Avatar.Piece piece : pieces) {
            final Mesh m = piece.mesh();
            for (int t = 0; t < m.triangles(); t++) {
                laid(z, m.corner(t, 0), m.corner(t, 1), m.corner(t, 2));
            }
        }
        return z;
    }

    /** The triangle {@code p}, {@code q}, {@code r} laid over the spots of {@code z} it covers, the furthest kept. */
    private void laid(final double[][] z, final Vec3 p, final Vec3 q, final Vec3 r) {
        final double d = (q.y() - r.y()) * (p.x() - r.x()) + (r.x() - q.x()) * (p.y() - r.y());
        if (Math.abs(d) < 1e-12) {
            return;
        }
        final int i0 = Math.max(0, (int) Math.ceil((Math.min(p.x(), Math.min(q.x(), r.x())) - LEFT) / FINE));
        final int i1 = Math.min(z.length - 1, (int) Math.floor((Math.max(p.x(), Math.max(q.x(), r.x())) - LEFT)
                / FINE));
        final int j0 = Math.max(0, (int) Math.ceil((Math.min(p.y(), Math.min(q.y(), r.y())) - LOW) / FINE));
        final int j1 = Math.min(z[0].length - 1, (int) Math.floor((Math.max(p.y(), Math.max(q.y(), r.y())) - LOW)
                / FINE));
        for (int i = i0; i <= i1; i++) {
            for (int j = j0; j <= j1; j++) {
                final double x = LEFT + i * FINE;
                final double y = LOW + j * FINE;
                final double u = ((q.y() - r.y()) * (x - r.x()) + (r.x() - q.x()) * (y - r.y())) / d;
                final double v = ((r.y() - p.y()) * (x - r.x()) + (p.x() - r.x()) * (y - r.y())) / d;
                if (u >= 0 && v >= 0 && u + v <= 1) {
                    final double at = u * p.z() + v * q.z() + (1 - u - v) * r.z();
                    z[i][j] = Double.isNaN(z[i][j]) || at < z[i][j] ? at : z[i][j];
                }
            }
        }
    }

    /** The glyph's face laid on {@code plate}, facing out from the back, as one reading it from behind sees it. */
    private Mesh sheet(final List<Letter> letters, final Plate plate) {
        final Vec3 out = new Vec3(plate.b(), plate.c(), -1).unit();
        final Forming forming = new Forming(new Vec3(plate.across(), plate.up(), 0));
        for (final Letter letter : letters) {
            for (final Triangle t : letter.triangles()) {
                forming.faced(point(forming, t.a(), plate, out), point(forming, t.b(), plate, out),
                        point(forming, t.c(), plate, out));
            }
        }
        return forming.formed();
    }

    private int point(final Forming forming, final Flat flat, final Plate plate, final Vec3 out) {
        final double x = plate.across() + flat.x();
        final double y = plate.up() + flat.y();
        return forming.point(new Vec3(x, y, plate.z(x, y)), out);
    }
}
