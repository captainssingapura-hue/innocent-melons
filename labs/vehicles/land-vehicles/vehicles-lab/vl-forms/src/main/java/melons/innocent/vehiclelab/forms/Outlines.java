package melons.innocent.vehiclelab.forms;

import java.util.ArrayList;
import java.util.List;

/**
 * Outlines a pressing is drawn with, each round to the left, every round one {@code round} points round: a round hole;
 * a slot, two half rounds joined straight, round where it is no longer than wide; an I-beam's section; and a tab,
 * as a bracket's cheek is, wide at its foot and rounded round the hole at its tip.
 *
 * @param round how many points a whole round is drawn in
 */
public record Outlines(int round) {

    /** A round {@code radius} about {@code middle}. */
    public List<Spot> circle(final Spot middle, final double radius) {
        final List<Spot> spots = new ArrayList<>();
        for (int k = 0; k < round; k++) {
            final double a = 2 * Math.PI * k / round;
            spots.add(new Spot(middle.u() + radius * Math.cos(a), middle.v() + radius * Math.sin(a)));
        }
        return spots;
    }

    /** A slot about {@code middle}, {@code length} end to end along, {@code wide} across. */
    public List<Spot> slot(final Spot middle, final double length, final double wide) {
        final double r = wide / 2;
        final double reach = Math.max(0, length / 2 - r);
        if (reach < 1e-9) {
            return circle(middle, r);
        }
        final List<Spot> spots = new ArrayList<>();
        final int half = Math.max(2, round / 2);
        for (int k = 0; k <= half; k++) {
            final double a = -Math.PI / 2 + Math.PI * k / half;
            spots.add(new Spot(middle.u() + reach + r * Math.cos(a), middle.v() + r * Math.sin(a)));
        }
        for (int k = 0; k <= half; k++) {
            final double a = Math.PI / 2 + Math.PI * k / half;
            spots.add(new Spot(middle.u() - reach + r * Math.cos(a), middle.v() + r * Math.sin(a)));
        }
        return spots;
    }

    /**
     * An I-beam's section about its middle, as a forged link's is: {@code wide} across its flanges, {@code high} over
     * them, its web {@code web} thick and its flanges {@code flange} thick.
     */
    public List<Spot> ibeam(final double wide, final double high, final double web, final double flange) {
        final double w = wide / 2;
        final double h = high / 2;
        final double t = web / 2;
        return List.of(new Spot(-w, -h), new Spot(w, -h), new Spot(w, -h + flange), new Spot(t, -h + flange),
                new Spot(t, h - flange), new Spot(w, h - flange), new Spot(w, h), new Spot(-w, h),
                new Spot(-w, h - flange), new Spot(-t, h - flange), new Spot(-t, -h + flange),
                new Spot(-w, -h + flange));
    }

    /** {@code outline} with each of its corners begun and ended {@code by} from where it is, and round between. */
    public List<Spot> rounded(final List<Spot> outline, final double by) {
        final int steps = Math.max(2, round / 4);
        final List<Spot> spots = new ArrayList<>();
        for (int k = 0; k < outline.size(); k++) {
            final Spot corner = outline.get(k);
            final Spot from = towards(corner, outline.get(Math.floorMod(k - 1, outline.size())), by);
            final Spot to = towards(corner, outline.get((k + 1) % outline.size()), by);
            for (int s = 0; s <= steps; s++) {
                final double t = (double) s / steps;
                final double a = (1 - t) * (1 - t);
                final double b = 2 * t * (1 - t);
                spots.add(new Spot(a * from.u() + b * corner.u() + t * t * to.u(),
                        a * from.v() + b * corner.v() + t * t * to.v()));
            }
        }
        return spots;
    }

    /** The spot {@code by} from {@code from} on the way to {@code to}. */
    private Spot towards(final Spot from, final Spot to, final double by) {
        final double share = by / from.distance(to);
        return new Spot(from.u() + share * (to.u() - from.u()), from.v() + share * (to.v() - from.v()));
    }

    /**
     * A tab standing up from its foot along {@code v} = nought, {@code foot} wide there, to its tip, a round
     * {@code tip} about the spot {@code reach} up the middle.
     */
    public List<Spot> tab(final double foot, final double reach, final double tip) {
        final List<Spot> spots = new ArrayList<>();
        spots.add(new Spot(-foot / 2, 0));
        spots.add(new Spot(foot / 2, 0));
        final int half = Math.max(2, round / 2);
        for (int k = 0; k <= half; k++) {
            final double a = Math.PI * k / half;
            spots.add(new Spot(tip * Math.cos(a), reach + tip * Math.sin(a)));
        }
        return spots;
    }
}
