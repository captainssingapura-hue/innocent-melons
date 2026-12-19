package melons.innocent.signs.lettering;

import java.util.ArrayList;
import java.util.List;

/**
 * A line of text written as lettering: each character's glyph set after the one before by its advance, the whole
 * fitted to a box and laid about the box's middle, in centimetres. To be done when a mesh is made, never while a
 * picture is drawn.
 *
 * @param glyphs where the glyphs are taken from and kept
 */
public record Writing(Glyphs glyphs) {

    /** {@code text} fitted to {@code fit}, each character a letter; nothing where it has no ink. */
    public List<Letter> written(final String text, final Fit fit) {
        final List<Glyph> line = new ArrayList<>();
        final List<Double> starts = new ArrayList<>();
        double pen = 0;
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        double left = Double.MAX_VALUE;
        double right = -Double.MAX_VALUE;
        for (final int code : text.strip().codePoints().toArray()) {
            final Glyph glyph = glyphs.of(code);
            for (final Ring ring : glyph.rings()) {
                for (final Flat point : ring.points()) {
                    low = Math.min(low, point.y());
                    high = Math.max(high, point.y());
                    left = Math.min(left, pen + point.x());
                    right = Math.max(right, pen + point.x());
                }
            }
            line.add(glyph);
            starts.add(pen);
            pen += glyph.advance();
        }
        if (high <= low || right <= left) {
            return List.of();
        }
        final double up = fit.high() / (high - low);
        final double across = Math.min(up, fit.wide() / (right - left));
        final double byX = fit.centred() ? -(left + right) / 2 : -left - fit.wide() / 2 / across;
        final double byY = -(low + high) / 2;
        final List<Letter> letters = new ArrayList<>();
        for (int at = 0; at < line.size(); at++) {
            final Glyph glyph = line.get(at);
            if (!glyph.rings().isEmpty()) {
                letters.add(laid(glyph, starts.get(at) + byX, byY, across, up));
            }
        }
        return letters;
    }

    /** One glyph moved and scaled to where it lies. */
    private Letter laid(final Glyph glyph, final double byX, final double byY, final double across,
                        final double up) {
        final List<Triangle> triangles = glyph.triangles().stream().map(one -> new Triangle(one.a().moved(byX, byY,
                across, up), one.b().moved(byX, byY, across, up), one.c().moved(byX, byY, across, up))).toList();
        final List<Edge> edges = new ArrayList<>();
        for (final Ring ring : glyph.rings()) {
            ring.edges().forEach(edge -> edges.add(new Edge(edge.from().moved(byX, byY, across, up),
                    edge.to().moved(byX, byY, across, up))));
        }
        return new Letter(glyph.code(), triangles, edges);
    }
}
