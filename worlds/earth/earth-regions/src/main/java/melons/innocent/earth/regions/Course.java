package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The course of a piece of a border over the ground: from one end to the other never far from where it is drawn, by
 * whatever way is best on what the border follows, and near each corner of the drawn line in turn, so that no bend of a
 * river is cut off.
 *
 * @param ground    the ground
 * @param following what there is to follow on it
 * @param border    the border
 * @param legs      the legs of the piece as it is drawn
 * @param rivers    the cells under the rivers that are borders, which none that is of mountains goes over
 */
record Course(Ground ground, Following following, Border border, List<Leg> legs, Set<Integer> rivers) {

    /** How near each corner it goes, in kilometres. */
    private static final double CORNER = 12;
    /** What a kilometre costs more as far off the drawn line as it may go. */
    private static final double FAR = 2;
    /** What a kilometre costs more that is not on what is followed at all; one that is wholly on it costs one. */
    private static final double RIVER = 14;
    private static final double FOOT = 9;
    /** How fast that falls as the foot of the mountains gets plainer. */
    private static final double PLAIN = 5;
    private static final double OVER_A_RIVER = 60;

    /** The cells of the best way from one to another, near the drawn line's ends. */
    List<Integer> way(final int from, final int to) {
        final double side = border.follows() == Follows.FOOT ? following.side(border) : 0;
        final List<Stretch> stretches = new ArrayList<>();
        Map<Integer, Double> come = Map.of(from, 0.0);
        for (final Leg leg : legs) {
            final Stretch stretch = new Stretch(ground, leg);
            final double greatest = border.follows() == Follows.RIVER ? stretch.greatest(following::drained) : 0;
            stretch.from(come, cell -> cost(cell, leg, side, greatest));
            come = stretch.come(CORNER);
            stretches.add(stretch);
        }
        return back(stretches, to);
    }

    /** What a kilometre costs at a cell on a leg. */
    private double cost(final int cell, final Leg leg, final double side, final double greatest) {
        final Spot spot = ground.spot(cell);
        final double off = leg.off(spot) / Stretch.OFF;
        final double more = border.follows() == Follows.RIVER
                ? RIVER * (1 - Math.log1p(following.drained(cell)) / Math.log1p(greatest))
                : FOOT / (1 + PLAIN * Math.pow(following.foot(spot, leg, side), 2))
                + (rivers.contains(cell) ? OVER_A_RIVER : 0);
        return 1 + more + FAR * off * off;
    }

    private List<Integer> back(final List<Stretch> stretches, final int to) {
        final LinkedHashSet<Integer> way = new LinkedHashSet<>(List.of(to));
        for (final Stretch stretch : stretches.reversed()) {
            for (int cell = stretch.before(way.getLast()); cell >= 0; cell = stretch.before(cell)) {
                // where it comes back to where it was, all it did in between is left out
                while (way.contains(cell)) {
                    way.removeLast();
                }
                way.add(cell);
            }
        }
        return List.copyOf(way.reversed());
    }
}
