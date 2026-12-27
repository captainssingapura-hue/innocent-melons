package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Where a study's borders meet, brought to what the borders there follow: one spot for all of them, so that they meet
 * still. A spot in the sea, or where none follows anything, stays where it is.
 */
final class Joints {

    /** How far one may be brought, in kilometres. */
    private static final double FAR = 25;
    /** A river is surer than the foot of mountains, and than how far off it was drawn. */
    private static final double RIVER = 4;

    private final Ground ground;
    private final Following following;
    private final Map<Spot, Integer> uses = new HashMap<>();
    private final Map<Spot, Spot> brought = new HashMap<>();

    /** Those of {@code borders}. */
    Joints(final Ground ground, final Following following, final List<Border> borders) {
        this.ground = ground;
        this.following = following;
        borders.forEach(border -> border.line().forEach(spot -> uses.merge(spot, 1, Integer::sum)));
        for (final Border border : borders) {
            for (final Spot end : List.of(border.line().getFirst(), border.line().getLast())) {
                brought.computeIfAbsent(end, one -> best(one, borders));
            }
        }
        uses.forEach((spot, many) -> {
            if (many > 1) {
                brought.computeIfAbsent(spot, one -> best(one, borders));
            }
        });
    }

    /** Whether more than one border goes there, or one ends there. */
    boolean joint(final Spot drawn) {
        return brought.containsKey(drawn);
    }

    /** Whether more than one border goes there. */
    boolean shared(final Spot drawn) {
        return uses.get(drawn) > 1;
    }

    /** Where a spot of a drawn line is now. */
    Spot now(final Spot drawn) {
        return brought.getOrDefault(drawn, drawn);
    }

    private Spot best(final Spot drawn, final List<Border> borders) {
        final int from = ground.cell(drawn);
        final List<Border> there = borders.stream().filter(following::found).filter(border -> border.line().contains(
                drawn)).toList();
        if (there.isEmpty() || ground.metres()[from] < 0) {
            return drawn;
        }
        final int down = (int) (FAR / Ground.KM);
        final int across = (int) (down / ground.narrow(from));
        final int[] near = IntStream.rangeClosed(-down, down).flatMap(row -> IntStream.rangeClosed(-across, across).map(
                column -> ground.beside(from, row, column))).filter(cell -> cell >= 0 && ground.metres()[cell] >= 0
                && ground.spot(cell).km(drawn) < FAR).toArray();
        final double[] good = new double[near.length];
        final double most = IntStream.of(near).mapToDouble(following::drained).max().orElse(1);
        for (final Border border : there) {
            final double side = following.side(border);
            final Leg leg = leg(border, drawn);
            for (int one = 0; one < near.length; one++) {
                good[one] += border.follows() == Follows.RIVER ? RIVER * Math.log1p(following.drained(near[one])) / Math
                        .log1p(most) : following.foot(ground.spot(near[one]), leg, side);
            }
        }
        int best = 0;
        for (int one = 0; one < near.length; one++) {
            good[one] -= Math.pow(ground.spot(near[one]).km(drawn) / FAR, 2);
            best = good[one] > good[best] ? one : best;
        }
        return near.length == 0 ? drawn : ground.spot(near[best]);
    }

    private Leg leg(final Border border, final Spot at) {
        final int number = Math.max(1, border.line().indexOf(at));
        return new Leg(border.line().get(number - 1), border.line().get(number));
    }
}
