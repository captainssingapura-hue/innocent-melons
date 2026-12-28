package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.globe.Water;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** All the lakes there are, found quickly from where they are. */
public final class Lakes implements Water {

    /** A lake is seen from where it would be so many dots across, were it square. */
    private static final double DOTS = 2;
    private static final int ROUND = 360;

    private final List<Lake> all;
    /** Those that have anything in each square degree, the largest first. */
    private final Map<Integer, List<Lake>> squares = new HashMap<>();

    /** These, the largest first. */
    public Lakes(final List<Lake> lakes) {
        all = lakes.stream().sorted(Comparator.comparingDouble(Lake::km).reversed()).toList();
        all.forEach(this::placed);
    }

    /** Those on a map, with what else is known of any, brought to the land; none, where how high it is is not known. */
    public Lakes(final List<Outline> outlines, final List<Known> known, final Relief relief) {
        this(relief.known() ? new Parts(outlines.parallelStream().map(new Fitting(relief, new Matching(known))::of)
                .flatMap(Optional::stream).toList()).level() : List.of());
    }

    /** All of them, the largest first. */
    public List<Lake> all() {
        return all;
    }

    /** The lake a spot is in, where it is in one. */
    public Optional<Lake> at(final Spot spot) {
        return at(spot.north(), spot.east(), 0);
    }

    @Override
    public double depth(final double north, final double east, final double metres, final double apart) {
        return at(north, east, apart).map(lake -> lake.kind() == Outline.Kind.DRY ? DRY : Math.max(1, lake.level()
                - metres)).orElse(0.0);
    }

    private Optional<Lake> at(final double north, final double east, final double apart) {
        final List<Lake> here = squares.get(square((int) Math.floor(90 - north), (int) Math.floor(east + 180)));
        if (here == null) {
            return Optional.empty();
        }
        final double least = DOTS * Math.toRadians(apart) * Spot.RADIUS_KM;
        for (final Lake lake : here) {
            if (lake.km() < least * least) {
                return Optional.empty();
            }
            if (lake.covers(north, east)) {
                return Optional.of(lake);
            }
        }
        return Optional.empty();
    }

    private void placed(final Lake lake) {
        final Patch water = lake.water();
        final int cells = Patch.TO_A_DEGREE;
        for (int row = Math.floorDiv(water.north(), cells); row * cells < water.north() + water.rows(); row++) {
            for (int column = Math.floorDiv(water.west(), cells); column * cells < water.west() + water.columns();
                 column++) {
                squares.computeIfAbsent(square(row, column), none -> new ArrayList<>()).add(lake);
            }
        }
    }

    private int square(final int row, final int column) {
        return row * ROUND + Math.floorMod(column, ROUND);
    }
}
