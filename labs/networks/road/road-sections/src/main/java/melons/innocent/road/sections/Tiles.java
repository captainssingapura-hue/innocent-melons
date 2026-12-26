package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Which sections of a map are near which, and where: the map is laid out in square tiles, and each section lies on
 * some of them. What two of them have in common can only be on a tile that both lie on.
 */
final class Tiles {

    private static final double WIDE = 1_000;
    /** How far apart places round a section are at which the tiles it lies on are told, in centimetres. */
    private static final double APART = 300;

    /** A tile, so many across and so many up the map. */
    record Tile(long x, long z) {

        double left() {
            return x * WIDE;
        }

        double low() {
            return z * WIDE;
        }

        double wide() {
            return WIDE;
        }
    }

    /** Two sections that lie on a tile together. */
    record Pair(String one, String other) {
    }

    private final Map<Pair, List<Tile>> shared = new LinkedHashMap<>();

    Tiles(final MapWorks map) {
        final Map<Tile, List<String>> on = new LinkedHashMap<>();
        map.works().forEach((name, works) -> under(works).forEach(tile -> {
            final List<String> there = on.computeIfAbsent(tile, none -> new ArrayList<>());
            there.forEach(other -> shared.computeIfAbsent(new Pair(other, name), none -> new ArrayList<>()).add(tile));
            there.add(name);
        }));
    }

    /** Each two sections that lie on a tile together, and all the tiles they do. */
    Map<Pair, List<Tile>> shared() {
        return shared;
    }

    /**
     * The tiles a section lies on: those its edge goes over or close by; of a road those its lanes do besides, since
     * all of it is close by one or the other; and of anything else those whose middle it has.
     */
    private Set<Tile> under(final Works works) {
        final Set<Tile> under = new HashSet<>();
        double x0 = Double.POSITIVE_INFINITY;
        double z0 = Double.POSITIVE_INFINITY;
        double x1 = Double.NEGATIVE_INFINITY;
        double z1 = Double.NEGATIVE_INFINITY;
        for (final Pose at : works.outline(APART)) {
            by(at, under);
            x0 = Math.min(x0, at.x());
            z0 = Math.min(z0, at.z());
            x1 = Math.max(x1, at.x());
            z1 = Math.max(z1, at.z());
        }
        if (works instanceof PlainWorks plain) {
            plain.ways().forEach(way -> plain.path(way, APART).forEach(at -> by(at, under)));
            return under;
        }
        for (long x = tile(x0); x <= tile(x1); x++) {
            for (long z = tile(z0); z <= tile(z1); z++) {
                final Tile tile = new Tile(x, z);
                if (!under.contains(tile) && works.height(tile.left() + WIDE / 2, tile.low() + WIDE / 2).isPresent()) {
                    under.add(tile);
                }
            }
        }
        return under;
    }

    /** The tiles a place is on or close by. */
    private void by(final Pose at, final Set<Tile> under) {
        for (final double x : List.of(at.x() - APART, at.x() + APART)) {
            for (final double z : List.of(at.z() - APART, at.z() + APART)) {
                under.add(new Tile(tile(x), tile(z)));
            }
        }
    }

    private long tile(final double at) {
        return (long) Math.floor(at / WIDE);
    }
}
