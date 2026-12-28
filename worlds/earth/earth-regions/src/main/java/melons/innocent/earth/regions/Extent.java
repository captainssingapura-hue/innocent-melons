package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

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

    /** That of a study: its borders and the islands they do not go round. */
    Extent(final Study study) {
        this(Stream.concat(study.borders().stream().flatMap(border -> border.line().stream()), study.regions().stream()
                .flatMap(region -> region.seeds().stream())).toList());
    }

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
