package melons.innocent.maps.aotai.road.finding;

import melons.innocent.maps.aotai.road.finding.Curved.Place;

import java.util.List;

/**
 * The other carriageway, for one that comes over to it: that one keeps to the north of it, well away until the two come
 * together at a ramp, and crosses it nowhere.
 *
 * @param other where the other's left edge goes, eastward, place by place
 * @param meets where the two are beside each other, at the ramps
 */
record Beside(List<Place> other, List<Place> meets) {

    /** How far from each other they are at the ramp and all along the straight to it, and how far anywhere else. */
    private static final double THERE = 0.85;
    private static final double STRAIGHT = 400;
    private static final double AWAY = 35;
    /** How much further from each other they are to be for each metre back from there. */
    private static final double PARTS = 0.25;
    /** What a metre too near costs, a metre. */
    private static final double COSTS = 30;
    /** How deep it may go under the crest to come over, in a tunnel, in metres; and what a metre deeper costs. */
    static final double UNDER = -60;
    private static final double DEEP = 60;
    private static final double SPARE = 3;
    private static final double TIGHT = 2_000;

    /** What it costs to be so deep in the land, besides what that costs anyone: no deeper than it has to be. */
    double deep(final double over) {
        return DEEP * Math.max(0, UNDER + SPARE - over);
    }

    /** What a metre costs that a bend lacks of room: it comes over only where there is room for all of them. */
    double tight() {
        return TIGHT;
    }

    /** What it costs to go by a place, a metre. */
    double cost(final Place at) {
        final double back = meets.stream().mapToDouble(at::far).min().orElse(Double.POSITIVE_INFINITY);
        final double asked = Math.clamp(THERE + PARTS * (back - STRAIGHT), THERE, AWAY);
        return COSTS * Math.max(0, asked - north(at));
    }

    /** How far to the north of the other a place is; less than nothing, to the south. */
    private double north(final Place at) {
        double least = Double.POSITIVE_INFINITY;
        double north = 0;
        for (int k = 0; k + 1 < other.size(); k++) {
            final Place one = other.get(k);
            final double x = other.get(k + 1).x() - one.x();
            final double z = other.get(k + 1).z() - one.z();
            final double share = Math.clamp(((at.x() - one.x()) * x + (at.z() - one.z()) * z) / (x * x + z * z), 0, 1);
            final double far = Math.hypot(at.x() - one.x() - share * x, at.z() - one.z() - share * z);
            if (far < least) {
                least = far;
                north = (at.z() - one.z()) * x - (at.x() - one.x()) * z >= 0 ? far : -far;
            }
        }
        return north;
    }
}
