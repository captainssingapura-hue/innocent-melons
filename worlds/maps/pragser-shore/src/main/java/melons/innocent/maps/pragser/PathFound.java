package melons.innocent.maps.pragser;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.roads.finding.Fewer;
import melons.innocent.grounds.roads.finding.FittedHeights;
import melons.innocent.grounds.roads.finding.FittedLine;
import melons.innocent.grounds.roads.finding.Rounded;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;

/**
 * Proposes the path round the lake from the line a map has of it, to be written down: where it goes, and then how high
 * it is along that. Nobody asks it again once that is written.
 *
 * @param land  the land as it lies
 * @param datum how high over the sea that land's height of nothing is, in centimetres
 * @param water and how high the lake stands, in the land's own heights
 */
public record PathFound(Relief land, double datum, double water) {

    // in centimetres
    /** How far off the map's line it may lie, and how far over the water it lies at the least. */
    private static final double REACH = 600;
    private static final double DRY = 60;
    /** How far it may lie off what is best, for being told by fewer corners and fewer heights. */
    private static final double ASIDE = 60;
    private static final double UP = 15;
    /** How far round its tightest bends go. */
    private static final double ROUND = 500;
    /** How far apart its corners are at the least, so that there is room for a curve round each. */
    private static final double CORNERS = 500;
    /** How far apart its heights are found, and how far it is level where the ring closes. */
    private static final double APART = 200;
    private static final double CLOSED = 400;
    /** How steep it is while it is gentle, and how steep it is at the most, up for a way along. */
    private static final double GENTLE = 0.12;
    private static final double STEEPEST = 0.5;

    /** It, found along {@code mapped}, that comes back to where it begins. */
    public LakePath path(final List<Spot> mapped) {
        final List<Spot> fitted = new FittedLine(land, REACH, water + DRY, GENTLE).along(mapped, true);
        final List<Spot> round = new Rounded(ROUND, CORNERS).of(fitted);
        final List<Spot> fewer = new Fewer(ASIDE, Double.POSITIVE_INFINITY).of(round);
        // the last is beside the first
        final List<Corner> corners = fewer.subList(0, fewer.size() - 1).stream().map(one -> new Corner(Math.rint(one
                .across()), Math.rint(one.along()))).toList();
        return new LakePath(corners, heights(new LakePath(corners, List.of()).level()));
    }

    private List<Profile.Met> heights(final Trace road) {
        final int many = (int) Math.round(road.length() / APART);
        final double apart = road.length() / many;
        final List<Spot> middle = IntStream.rangeClosed(0, many).mapToObj(k -> road.at(k * apart)).map(end ->
                end.across(end.lanes().width() / 2)).map(this::spot).toList();
        final List<Double> up = new FittedHeights(land, water + DRY, STEEPEST).along(middle, apart);
        final double closes = Math.rint((up.getFirst() + up.getLast()) / 2 + datum);
        final List<Spot> told = new ArrayList<>(List.of(new Spot(0, closes, CLOSED)));
        for (int k = 0; k <= many; k++) {
            final double past = Math.min(k, many - k) * apart - CLOSED;
            if (past > APART / 2) {
                // no steeper than gently up or down to where it closes
                told.add(new Spot(0, Math.clamp(up.get(k) + datum, closes - GENTLE * past, closes + GENTLE * past), k
                        * apart));
            }
        }
        told.add(new Spot(0, closes, road.length() - CLOSED));
        final List<Profile.Met> heights = new ArrayList<>(List.of(new Profile.Met(0, closes)));
        new Fewer(ASIDE, UP).of(told).forEach(one -> heights.add(new Profile.Met(Math.rint(one.along()), Math.rint(one
                .up()))));
        heights.add(new Profile.Met(Math.rint(road.length()), closes));
        return heights;
    }

    private Spot spot(final Pose at) {
        return new Spot(at.x(), 0, at.z());
    }
}
