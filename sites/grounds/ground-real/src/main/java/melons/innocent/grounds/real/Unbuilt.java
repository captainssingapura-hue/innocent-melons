package melons.innocent.grounds.real;

import java.util.List;

/**
 * Where the land-cover map has a place as built on and it is no houses: the map tells a road, a runway or a racing
 * circuit from a village no more than its pictures do. It is told here by a map that has each by itself. Under a road
 * and on a circuit's ground there is grass, for the road is to be built there and until then there is none; and what
 * aircraft stand and roll on is bare.
 */
final class Unbuilt {

    /** What is written last counts: a road over an airfield is the airfield's, and all on a circuit is its own. */
    private static final List<MappedWays.Sort> ORDER = List.of(MappedWays.Sort.ROAD, MappedWays.Sort.AIRFIELD,
            MappedWays.Sort.CIRCUIT);
    private static final int AIRFIELD = 2;

    private final Squares squares;

    Unbuilt(final Place place, final List<MappedWays.Way> ways) {
        this.squares = new Squares(place);
        for (final MappedWays.Sort sort : ORDER) {
            ways.stream().filter(way -> way.sort() == sort).forEach(way -> squares.lay(way, 1 + ORDER.indexOf(sort)));
        }
    }

    /** What covers a spot the land-cover map has as built on. */
    Cover at(final double north, final double east) {
        final int written = squares.at(north, east);
        return written == 0 ? Cover.BUILT : written == AIRFIELD ? Cover.BARE : Cover.GRASS;
    }
}
