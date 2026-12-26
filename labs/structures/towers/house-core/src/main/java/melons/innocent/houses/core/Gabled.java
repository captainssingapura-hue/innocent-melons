package melons.innocent.houses.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The filling of a gable, in its own frame: across from under the ridge, up from the tie beam and out from the posts'
 * middles. It is the triangle over the end frame's tie beam, in as many pieces as the struts that stand in it leave,
 * each going up to the underside of the roof's deck and following its slope.
 */
record Gabled(Roofline line, Infill infill) {

    private static final double NONE = 0.5;

    Fabric fabric() {
        final List<Double> struts = new Carpentry(line).strutted();
        final List<Prism> all = new ArrayList<>();
        double from = -line.arris();
        for (final double strut : struts) {
            piece(all, from, strut - Carpentry.STRUT / 2);
            from = strut + Carpentry.STRUT / 2;
        }
        piece(all, from, line.arris());
        return new Fabric(List.of(), all);
    }

    /** The piece from {@code from} across to {@code to}, both on one side of the ridge, where there is any. */
    private void piece(final List<Prism> all, final double from, final double to) {
        if (to - from < NONE) {
            return;
        }
        final double half = infill.thick() / 2;
        final double low = line.under(from) - line.foot();
        final double high = line.under(to) - line.foot();
        final List<Spot> outline = new ArrayList<>(List.of(new Spot(from, 0, -half), new Spot(to, 0, -half)));
        if (high > NONE) {
            outline.add(new Spot(to, high, -half));
        }
        if (low > NONE) {
            outline.add(new Spot(from, low, -half));
        }
        all.add(new Prism(outline, new Spot(0, 0, 2 * half), infill.cover()));
    }
}
