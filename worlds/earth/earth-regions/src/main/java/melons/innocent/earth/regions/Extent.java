package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * How far the ground round some spots goes, in whole degrees. East and west it goes further near a pole, where a
 * degree is less land.
 *
 * @param spots the spots
 */
record Extent(List<Spot> spots) {

    /** So many degrees more than the spots themselves take. */
    private static final double ROUND = 1.5;
    /** No degree of longitude is taken for less of one of latitude than this. */
    private static final double LEAST = 0.2;

    /** Its northern edge. */
    double north() {
        return Math.min(90, Math.ceil(spots.stream().mapToDouble(Spot::north).max().orElseThrow() + ROUND));
    }

    /** How many degrees it goes down from there. */
    int down() {
        return (int) Math.ceil(north() - Math.max(-90, spots.stream().mapToDouble(Spot::north).min().orElseThrow()
                - ROUND));
    }

    /** Its western edge. */
    double west() {
        return Math.floor(spots.stream().mapToDouble(Spot::east).min().orElseThrow() - round());
    }

    /** How many degrees it goes across from there. */
    int across() {
        return (int) Math.ceil(spots.stream().mapToDouble(Spot::east).max().orElseThrow() + round() - west());
    }

    private double round() {
        final double furthest = spots.stream().mapToDouble(spot -> Math.abs(spot.north())).max().orElseThrow();
        return ROUND / Math.max(LEAST, Math.cos(Math.toRadians(furthest)));
    }
}
