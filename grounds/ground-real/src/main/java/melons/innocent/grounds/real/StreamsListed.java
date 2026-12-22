package melons.innocent.grounds.real;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lists how well the running water OpenStreetMap has in the place asked for lies in our own land:
 * {@code -Dground.main=StreamsListed}, with the options a real place's walk takes. For each sort of running water it
 * says how far over the lowest ground beside them its points lie, the lowest being looked for 30 and 60 m off to
 * either side, square to the line; how much of each line our land falls along, the way the map draws it; and how
 * far our land climbs against it. It fetches nothing: the map's water and the heights are to be in the cache already.
 */
public final class StreamsListed {

    private static final double[] OFF = {30, 60};

    private StreamsListed() {
    }

    public static void main(final String[] args) {
        final Place place = new Place();
        final Elevation elevation = new Elevation();
        final List<MappedWaters.Water> all = new MappedWaters(place).all().stream().filter(water -> water.lies()
                == MappedWaters.Lies.RUNNING).toList();
        for (final String sort : all.stream().map(MappedWaters.Water::sort).distinct().sorted().toList()) {
            final List<Double> over = new ArrayList<>();
            double falls = 0;
            double climbs = 0;
            double length = 0;
            double top = -Double.MAX_VALUE;
            double foot = Double.MAX_VALUE;
            for (final MappedWaters.Water water : all.stream().filter(one -> one.sort().equals(sort)).toList()) {
                double before = Double.NaN;
                for (int point = 0; point < water.points().size(); point++) {
                    final MappedWaters.At at = water.points().get(point);
                    final double here = elevation.metres(at.north(), at.east());
                    over.add(here - new StreamsListed().lowest(elevation, place, water.points().get(Math.max(0,
                            point - 1)), at, water.points().get(Math.min(water.points().size() - 1, point + 1)),
                            here));
                    if (!Double.isNaN(before)) {
                        falls += Math.max(0, before - here);
                        climbs += Math.max(0, here - before);
                    }
                    before = here;
                    top = Math.max(top, here);
                    foot = Math.min(foot, here);
                }
                length += water.length(place);
            }
            over.sort(Double::compare);
            System.out.println(String.format(Locale.ROOT, "%-7s %5.0f km, %5d points, from %4.0f m down to %4.0f m;"
                    + " over the lowest ground near: half within %.1f m, nine in ten within %.1f m, the worst %.0f m;"
                    + " %.0f%% of them within 3 m; falls %.0f m and climbs %.0f m against the way drawn", sort, length
                            / 1_000, over.size(), top, foot, over.get(over.size() / 2), over.get(over.size() * 9
                                    / 10), over.getLast(), 100.0 * over.stream().filter(one -> one <= 3).count()
                                            / over.size(), falls, climbs));
        }
    }

    /** The lowest our land is at a spot of a line or 30 or 60 m off it to either side, square to the line there. */
    private double lowest(final Elevation elevation, final Place place, final MappedWaters.At before,
                          final MappedWaters.At at, final MappedWaters.At after, final double here) {
        final double north = (after.north() - before.north()) * place.northward();
        final double east = (after.east() - before.east()) * place.eastward();
        final double along = Math.max(1e-9, Math.hypot(north, east));
        double lowest = here;
        for (final double off : OFF) {
            for (final double side : new double[] {-off, off}) {
                lowest = Math.min(lowest, elevation.metres(at.north() + side * east / along / place.northward(), at
                        .east() - side * north / along / place.eastward()));
            }
        }
        return lowest;
    }
}
