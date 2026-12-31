package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Coat;
import melons.innocent.parts.panels.DashboardSheet;
import melons.innocent.parts.panels.Facet;
import melons.innocent.parts.panels.Fitting;
import melons.innocent.parts.panels.PanelMock;
import melons.innocent.parts.panels.Piece;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A dashboard's mock on the card, drawn over the picture: each of its flat faces in the one colour it has as it stands
 * to a light over its left, those behind before those in front of them, and what is written on it over all.
 */
final class DashSeen implements AutoCloseable {

    private static final Vec3 LIGHT = new Vec3(-0.45, 0.7, -0.75).unit();
    /** How bright what is turned from the light is, of what faces it. */
    private static final double DARK = 0.35;
    /** How much deeper it is made than it is wide, a centimetre from the eye to each of the picture's units. */
    private static final double DEEP = 3.5;
    /** How far a hand goes to either side of up, in degrees. */
    private static final double SWEEP = 135;
    private static final double LETTER = 0.95;
    private static final double SMALL = 0.8;

    private final List<Drawn> all = new ArrayList<>();
    private final DashboardSheet sheet;

    /** A face on the card: what it is of, on which panel, and its colour with no light on or off it. */
    private record Drawn(DashboardSheet.Placed on, Piece piece, Shaped form, Vec3 colour) {
    }

    DashSeen(final DashboardSheet sheet, final Card card, final Laid laid) {
        this.sheet = sheet;
        for (final DashboardSheet.Placed on : sheet.panels()) {
            for (final Piece piece : new PanelMock(on.panel()).pieces()) {
                final double[] rgb = new Coat(Coat.Kind.GLOSS_PAINT, piece.colour()).rgb();
                for (final Facet facet : piece.facets()) {
                    all.add(new Drawn(on, piece, new Shaped(card, laid, piece.mesh(facet)), new Vec3(rgb[0], rgb[1],
                            rgb[2]).times(DARK + (1 - DARK) * Math.max(0, facet.out().dot(LIGHT)))));
                }
            }
        }
    }

    void drawn(final Pass pass, final Overlay.Over over, final Dash.Shown shown) {
        final DashPlaced placed = new DashPlaced(sheet, over.aspect());
        all.forEach(one -> over.form(pass, one.form(), at(one, placed, shows(one.piece(), shown)), colour(one, shows(one
                .piece(), shown))));
        sheet.panels().forEach(on -> written(new Pen(pass, over), on, placed, shown));
        shown.under().ifPresent(touched -> under(new Pen(pass, over), touched, placed));
    }

    private Wire.Shows shows(final Piece piece, final Dash.Shown shown) {
        return piece.of().map(Fitting::wired).map(shown.shows()::get).orElse(new Wire.Shows(0, false, false, ""));
    }

    private Mat4 at(final Drawn one, final DashPlaced placed, final Wire.Shows shows) {
        final Piece piece = one.piece();
        final double s = placed.size();
        final double thrown = switch (piece.moves()) {
            case THROWN -> piece.of().orElseThrow().high() * (shows.lit() ? 0.2 : -0.2);
            case SLIDES -> piece.of().orElseThrow().slid(shows.share());
            default -> 0;
        };
        final double turn = piece.moves() != Piece.Moves.TURNS ? 0 : Math.toRadians(shows.round() ? 360 * shows.share()
                : SWEEP * (2 * shows.share() - 1));
        return new Mat4(new double[] {s * Math.cos(turn), s * Math.sin(turn), 0, s * (one.on().across() + piece.at()
                .x()), -s * Math.sin(turn), s * Math.cos(turn), 0, placed.up() + s * (one.on().up() + piece.at().y()
                        + thrown), 0, 0, s * DEEP, 0, 0, 0, 0, 1});
    }

    private Vec3 colour(final Drawn one, final Wire.Shows shows) {
        if (one.piece().moves() != Piece.Moves.LIGHTS || !shows.lit()) {
            return one.colour();
        }
        return one.piece().of().orElseThrow().sort() == Fitting.Sort.LAMP ? new Vec3(0.95, 0.12, 0.06) : new Vec3(0.12,
                0.75, 0.3);
    }

    private void written(final Pen pen, final DashboardSheet.Placed on, final DashPlaced placed,
                         final Dash.Shown shown) {
        final double s = placed.size();
        final double middle = s * on.across();
        final double up = placed.up() + s * on.up();
        pen.middle(on.panel().title().toUpperCase(Locale.ROOT), middle, up + s * (on.panel().high() / 2 - 1.4), s
                * LETTER, s * on.panel().wide(), pen.light());
        for (final Fitting fitting : on.panel().fittings()) {
            final double across = middle + s * fitting.across();
            final double foot = up + s * (fitting.up() - fitting.high() / 2);
            pen.middle(fitting.label(), across, foot - s * 1.2, s * SMALL, s * (fitting.wide() + 1.4),
                    pen.light().times( 0.8));
            final String said = shown.shows().containsKey(fitting.wired()) ? shown.shows().get(fitting.wired()).said()
                    : "--";
            if (fitting.sort() == Fitting.Sort.SCREEN) {
                pen.middle(said.toUpperCase(Locale.ROOT), across, foot + s * 0.5, s, s * fitting.wide() * 0.9, new Vec3(
                        0.45, 1, 0.65));
            } else if (fitting.sort() == Fitting.Sort.GAUGE) {
                pen.middle(said, across, foot + s * 0.16 * fitting.high(), s * LETTER, s * fitting.wide() * 0.6, pen
                        .light());
            }
        }
    }

    /** What the pointer is on, marked, and how it is worked. */
    private void under(final Pen pen, final DashboardSheet.Touched touched, final DashPlaced placed) {
        final double s = placed.size();
        final Fitting on = touched.fitting();
        final double across = s * (touched.on().across() + on.across());
        final double up = placed.up() + s * (touched.on().up() + on.up());
        pen.box(across - s * on.wide() / 2, up - s * on.high() / 2, across + s * on.wide() / 2, up + s * on.high() / 2,
                pen.amber());
        pen.middle(switch (on.sort()) {
            case KNOB -> "CLICK ITS LEFT OR RIGHT HALF, OR TURN THE WHEEL";
            case LEVER -> "CLICK OVER ITS HANDLE OR UNDER IT, OR TURN THE WHEEL";
            default -> "CLICK";
        }, 0,
                placed.up() + s * (sheet.high() / 2 + 0.8), s * LETTER, Double.POSITIVE_INFINITY, pen.amber());
    }

    @Override
    public void close() {
        all.forEach(one -> one.form().close());
        all.clear();
    }
}
