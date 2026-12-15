package melons.innocent.singapore.map;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.Locale;

/**
 * What the map says of the road pointed at: which it is, what it is asked to be there, and how near it lies.
 *
 * @param island what is drawn
 */
record Pointed(Island island) implements StatelessFunctionalObject {

    private static final double METRE = 100;

    /** The road nearest a place, no further off than {@code within} metres, said; nothing if there is none. */
    String said(final double x, final double z, final double within, final Shown shown) {
        Drawn nearest = null;
        Drawn.At there = null;
        double least = within;
        for (final Drawn road : island.roads()) {
            final double[] m = road.middle();
            if ((shown.slips() || road.main()) && x > m[0] - 60 && x < m[1] + 60 && z > m[2] - 60 && z < m[3] + 60) {
                for (final Drawn.At at : road.places()) {
                    final double off = Math.max(0, Math.hypot(at.middleX() - x, at.middleZ() - z) - at.wide() / 2);
                    if (off < least) {
                        least = off;
                        nearest = road;
                        there = at;
                    }
                }
            }
        }
        return nearest == null ? "" : said(nearest, there);
    }

    private String said(final Drawn road, final Drawn.At at) {
        final Section section = section(road, at.s());
        final long lanes = section.laid().stream().filter(laid -> laid.wide() > 0).count() - 2;
        final String asked = road.mapped().road().asked() instanceof CommonRoad common
                ? String.format(Locale.ROOT, "%.0f km/h", common.speed()) : "";
        final String bend = switch (section.bend()) {
            case Bend.Straight straight -> "straight";
            case Bend.Curve(final double radius, final Side toward) -> String.format(Locale.ROOT, "curve of %.0f m to "
                    + "the %s", radius / METRE, toward.name().toLowerCase(Locale.ROOT));
        };
        return String.format(Locale.ROOT, "%s   %.2f km along of %.1f   %s   %d lane%s   %s   %s%.1f m off the real "
                + "line%s", road.mapped().road().name(), at.s() / 1_000, road.places().getLast().s() / 1_000, asked,
                lanes, lanes == 1 ? "" : "s", bend, at.carried() == Drawn.Carried.GROUND ? ""
                        : "on a " + at.carried().name().toLowerCase(Locale.ROOT) + "   ", at.off(),
                island.wrong(road, at.s()).map(f -> "\n" + f.said()).orElse(""));
    }

    private Section section(final Drawn road, final double s) {
        double end = 0;
        for (final Section section : road.mapped().road().sections()) {
            end += section.length().or(0.0) / METRE;
            if (s <= end) {
                return section;
            }
        }
        return road.mapped().road().sections().getLast();
    }
}
